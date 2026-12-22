package ru.vsu.fitness.analysis.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.vsu.fitness.analysis.client.ExerciseServiceClient;
import ru.vsu.fitness.analysis.client.MediaServiceClient;
import ru.vsu.fitness.analysis.dto.BestPoseData;
import ru.vsu.fitness.analysis.dto.StreamFeedbackEvent;
import ru.vsu.fitness.analysis.entity.*;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;
import ru.vsu.fitness.analysis.repository.*;
import ru.vsu.fitness.analysis.service.AnalysisManagementService;
import ru.vsu.fitness.analysis.service.ErrorDetectionService;
import ru.vsu.fitness.analysis.service.FeedbackGenerationService;
import ru.vsu.fitness.analysis.service.PoseAnalysisService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealTimeAnalysisManagementService implements AnalysisManagementService {
    private final PoseAnalysisService poseAnalysisService;
    private final ErrorDetectionService errorDetectionService;
    private final FeedbackGenerationService feedbackService;

    private final AnalysisSessionRepository sessionRepository;
    private final AnalysisResultRepository resultRepository;
    private final CompensationPatternRepository patternRepository;
    private final AnalysisFrameRepository frameRepository;
    private final PoseDataRepository poseDataRepository;

    private final MediaServiceClient mediaServiceClient;
    private final ExerciseServiceClient exerciseServiceClient;

    private final Map<UUID, SseEmitter> activeStreams = new ConcurrentHashMap<>();
    private final Map<UUID, AtomicBoolean> streamStopFlags = new ConcurrentHashMap<>();
    private final ExecutorService streamExecutor = Executors.newCachedThreadPool();

    @Transactional
    public AnalysisSession startAnalysisSession(String userId, UUID exerciseId, String videoStreamId) {
        log.info("Starting analysis session for user: {}, exercise: {}", userId, exerciseId);

        AnalysisSession session = AnalysisSession.builder()
                .sessionId(UUID.randomUUID())
                .userId(userId)
                .exerciseId(exerciseId)
                .videoStreamId(videoStreamId)
                .build();

        session.startAnalysis();
        sessionRepository.save(session);

        return session;
    }

    @Transactional
    public AnalysisFrame processFrame(AnalysisSession session, byte[] frameData) {
        log.info("Processing frame for session: {}", session.getSessionId());

        if (!session.isActive()) {
            throw new IllegalStateException("Session is not active");
        }

        // Извлечение позы из кадра
        PoseData detectedPose = poseAnalysisService.extractPoseFromFrame(frameData);

        poseDataRepository.save(detectedPose);

        // Получение эталонной позы
        List<PoseData> referencePoses = exerciseServiceClient.getReferencePose(session.getExerciseId());
        referencePoses.forEach(poseDataRepository::save);
        //poseDataRepository.save(referencePose);

        // Сравнение поз
        BestPoseData bestPoseData = poseAnalysisService.comparePoses(referencePoses, detectedPose);
        Float similarity = bestPoseData.score();
        PoseData referencePose = bestPoseData.poseData();

        // Обнаружение отклонений
        List<Deviation> deviations = poseAnalysisService.detectDeviations(referencePose, detectedPose);

        // Оценка серьезности отклонений
        deviations.forEach(deviation -> {
            deviation.getErrorRule().setSeverityLevel(errorDetectionService.evaluateSeverity(deviation, "intermediate"));
        });

        // Создание кадра анализа
        AnalysisFrame frame = new AnalysisFrame(session.getFrames().size() + 1);
        frame.setSession(session);
        frame.setDetectedPose(detectedPose);
        frame.setReferencePose(referencePose);
        frame.setDeviations(deviations);
        frame.setSimilarityScore(similarity);

        frameRepository.save(frame);
        session.getFrames().add(frame);

        // Генерация обратной связи в реальном времени
        deviations.stream()
                .filter(errorDetectionService::requiresImmediateFeedback)
                .forEach(deviation -> {
                    String feedback = feedbackService.generateRealTimeFeedback(deviation, "intermediate");
                    streamRealTimeFeedback(session, feedback);
                });

        return frame;
    }

    @Transactional
    public AnalysisResult completeAnalysis(AnalysisSession session) {
        log.info("Completing analysis for session: {}", session.getSessionId());

        session.completeAnalysis();
        log.info("Save session");
        sessionRepository.save(session);

        // Подсчет результатов
        List<Deviation> allDeviations = session.getFrames().stream()
                .flatMap(frame -> frame.getDeviations().stream())
                .toList();

        List<Deviation> criticalErrors = allDeviations.stream()
                .filter(d -> d.getErrorRule().getSeverityLevel() == SeverityLevel.CRITICAL || d.getErrorRule().getSeverityLevel() == SeverityLevel.HIGH)
                .toList();

        List<Deviation> minorErrors = allDeviations.stream()
                .filter(d -> d.getErrorRule().getSeverityLevel() == SeverityLevel.LOW || d.getErrorRule().getSeverityLevel() == SeverityLevel.MEDIUM)
                .toList();

        // Вычисление общей оценки
        float averageSimilarity = session.getFrames().stream()
                .map(AnalysisFrame::getSimilarityScore)
                .reduce(0.0f, Float::sum) / session.getFrames().size();

        float overallScore = averageSimilarity * 100;

        // Идентификация паттернов компенсации
        List<CompensationPattern> patterns = criticalErrors.stream()
                .map(poseAnalysisService::identifyCompensationPattern)
                .toList();

        // Генерация итогового отчета
        String summaryFeedback = generateSummaryFeedback(overallScore);

        AnalysisResult result = AnalysisResult.builder()
                .resultId(UUID.randomUUID())
                .sessionId(session.getSessionId())
                .overallScore(overallScore)
                .summaryFeedback(summaryFeedback)
                .generatedAt(LocalDateTime.now())
                .build();

        patterns.forEach(p -> p.setResult(result));
        allDeviations.forEach(d -> d.setResult(result));

        result.setErrors(allDeviations);
        result.setCompensationPatterns(patterns);

        return result;
    }

    public void startStream(UUID sessionId, SseEmitter emitter) {
        activeStreams.put(sessionId, emitter);
        AtomicBoolean stopFlag = new AtomicBoolean(false);
        streamStopFlags.put(sessionId, stopFlag);

        // Обработчики жизненного цикла SSE
        emitter.onCompletion(() -> {
            log.info("SSE stream completed for session: {}", sessionId);
            cleanupStream(sessionId);
        });
        emitter.onTimeout(() -> {
            log.warn("SSE stream timeout for session: {}", sessionId);
            stopFlag.set(true);
            cleanupStream(sessionId);
        });
        emitter.onError(ex -> {
            log.error("SSE stream error for session: {}", sessionId, ex);
            stopFlag.set(true);
            cleanupStream(sessionId);
        });

        // Получаем сессию из БД
        AnalysisSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        // Запускаем асинхронный цикл обработки кадров
        streamExecutor.submit(() -> processStreamLoop(session, emitter, stopFlag));
    }

    public void stopStream(UUID sessionId) {
        log.info("Stopping stream for session: {}", sessionId);
        AtomicBoolean stopFlag = streamStopFlags.get(sessionId);
        if (stopFlag != null) {
            stopFlag.set(true);
        }
        cleanupStream(sessionId);
    }

    private void cleanupStream(UUID sessionId) {
        activeStreams.remove(sessionId);
        streamStopFlags.remove(sessionId);
    }

    private void processStreamLoop(AnalysisSession session, SseEmitter emitter, AtomicBoolean stopFlag) {
        UUID sessionId = session.getSessionId();
        log.info("Starting stream processing loop for session: {}", sessionId);

        try {
            int frameNumber = 0;
            // пока MediaServiceClient отдаёт кадры
            while (!stopFlag.get() && session.isActive()) {

                // 1. Получаем следующий кадр от Media Service (заглушка)
                byte[] frameData = mediaServiceClient.getNextFrame(session.getVideoStreamId());
                if (frameData == null) {
                    log.info("No more frames from Media Service for session: {}", sessionId);
                    break;
                }

                frameNumber++;

                // 2. Обрабатываем кадр
                AnalysisFrame frame = processFrame(session, frameData);

                // 3. Генерируем обратную связь для критических отклонений
                List<String> feedbacks = frame.getDeviations().stream()
                        .filter(errorDetectionService::requiresImmediateFeedback)
                        .map(deviation -> feedbackService.generateRealTimeFeedback(deviation, "intermediate"))
                        .toList();

                // 4. Отправляем SSE событие клиенту
                StreamFeedbackEvent event = StreamFeedbackEvent.builder()
                        .eventType("FRAME_ANALYSIS")
                        .frameNumber(frameNumber)
                        .similarityScore(frame.getSimilarityScore())
                        .message(feedbacks.isEmpty() ? "Техника верна" : String.join("; ", feedbacks))
                        .build();

                sendSseEvent(emitter, event);

                // Имитация задержки между кадрами (~30 FPS)
                Thread.sleep(33);
            }

            // 5. Завершаем анализ, если поток не был остановлен принудительно
            if (!stopFlag.get()) {
                AnalysisResult result = completeAnalysis(session);

                StreamFeedbackEvent completionEvent = StreamFeedbackEvent.builder()
                        .eventType("COMPLETION")
                        .frameNumber(frameNumber)
                        .overallScore(result.getOverallScore())
                        .message(result.getSummaryFeedback())
                        .errorsCount(result.getErrors().size())
                        .build();

                sendSseEvent(emitter, completionEvent);
                emitter.complete();
                resultRepository.save(result);
            }

        } catch (InterruptedException e) {
            log.warn("Stream processing interrupted for session: {}", sessionId);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("Error during stream processing for session: {}", sessionId, e);
            try {
                StreamFeedbackEvent errorEvent = StreamFeedbackEvent.builder()
                        .eventType("ERROR")
                        .message("Ошибка обработки: " + e.getMessage())
                        .build();
                sendSseEvent(emitter, errorEvent);
                emitter.completeWithError(e);
            } catch (Exception ex) {
                log.error("Failed to send error event", ex);
            }
        } finally {
            cleanupStream(sessionId);
        }
    }

    private void sendSseEvent(SseEmitter emitter, StreamFeedbackEvent event) {
        try {
            emitter.send(SseEmitter.event()
                    .name(event.getEventType().toLowerCase())
                    .data(event));
        } catch (IOException e) {
            log.warn("Failed to send SSE event (client disconnected?)", e);
        }
    }

    public void streamRealTimeFeedback(AnalysisSession session, String feedback) {
        log.info("Streaming feedback for session {}: {}", session.getSessionId(), feedback);
        // здесь будет отправка
    }

    public List<AnalysisSession> getActiveSessions(String userId) {
        return sessionRepository.findActiveSessionsByUser(userId);
    }

    public AnalysisResult getResult(UUID sessionId) {
        return resultRepository.findBySessionId(sessionId);
    }

    public List<CompensationPattern> getPatterns(String deviationType) {
        return deviationType == null ? new ArrayList<>() : patternRepository.findByDeviationType(DeviationType.valueOf(deviationType));
    }

    private String generateSummaryFeedback(float score) {
        if (score >= 90) {
            return "Отличное выполнение! Техника на высоте.";
        } else if (score >= 70) {
            return "Хорошее выполнение, но есть небольшие недочеты.";
        } else if (score >= 50) {
            return "Удовлетворительное выполнение. Рекомендуется работа над техникой.";
        } else {
            return "Требуется значительная работа над техникой выполнения упражнения.";
        }
    }

    @Override
    public List<AnalysisFrame> getFrames() {
        return frameRepository.findAll();
    }
}
