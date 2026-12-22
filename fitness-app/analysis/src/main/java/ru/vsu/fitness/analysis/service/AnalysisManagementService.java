package ru.vsu.fitness.analysis.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.vsu.fitness.analysis.entity.AnalysisFrame;
import ru.vsu.fitness.analysis.entity.AnalysisResult;
import ru.vsu.fitness.analysis.entity.AnalysisSession;
import ru.vsu.fitness.analysis.entity.CompensationPattern;

import java.util.List;
import java.util.UUID;

public interface AnalysisManagementService {
    AnalysisSession startAnalysisSession(String userId, UUID exerciseId, String videoStreamId);
    AnalysisFrame processFrame(AnalysisSession session, byte[] frameData);
    AnalysisResult completeAnalysis(AnalysisSession session);
    void streamRealTimeFeedback(AnalysisSession session, String feedback);
    List<AnalysisSession> getActiveSessions(String userId);
    AnalysisResult getResult(UUID sessionId);
    List<CompensationPattern> getPatterns(String deviationType);

    void startStream(UUID sessionId, SseEmitter emitter);

    List<AnalysisFrame> getFrames();
}
