package ru.vsu.fitness.analysis.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.vsu.fitness.analysis.dto.*;
import ru.vsu.fitness.analysis.entity.AnalysisFrame;
import ru.vsu.fitness.analysis.entity.AnalysisResult;
import ru.vsu.fitness.analysis.entity.AnalysisSession;
import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.mapper.DtoMapper;
import ru.vsu.fitness.analysis.service.AnalysisManagementService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/analysis")
@RequiredArgsConstructor
public class AnalysisRestController {
    private final AnalysisManagementService analysisService;
    private final DtoMapper dtoMapper;

    @PostMapping("/sessions")
    public ResponseEntity<AnalysisSessionDto> startSession(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody StartSessionRequest request) {

        log.info("Starting analysis session for user: {}", userId);

        AnalysisSession session = analysisService.startAnalysisSession(
                userId,
                request.getExerciseId(),
                request.getVideoStreamId()
        );

        return ResponseEntity.ok(dtoMapper.toSessionDto(session));
    }

    @PostMapping("/sessions/{sessionId}/stream")
    public ResponseEntity<SseEmitter> streamAnalysis(
            @PathVariable UUID sessionId,
            @RequestBody StreamAnalysisRequest request) {

        log.info("Starting analysis stream for session: {}", sessionId);

        SseEmitter emitter = new SseEmitter(30_000L); // таймаут 30 sek

        analysisService.startStream(sessionId, emitter);

        return ResponseEntity.ok(emitter);
    }

    @GetMapping("/sessions/{sessionId}/result")
    public ResponseEntity<AnalysisResultDto> getResult(
            @PathVariable UUID sessionId) {

        log.info("Getting result for session: {}", sessionId);

        AnalysisResult result = analysisService.getResult(sessionId);

        if (result == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(dtoMapper.toResultDto(result));
    }

    @GetMapping("/patterns")
    public ResponseEntity<List<CompensationPatternDto>> getPatterns(
            @RequestParam(required = false) String deviationType) {

        log.info("Getting compensation patterns");

        List<CompensationPattern> patterns = analysisService.getPatterns(deviationType);

        List<CompensationPatternDto> dtos = patterns.stream()
                .map(dtoMapper::toPatternDto)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/sessions/active")
    public ResponseEntity<List<AnalysisSessionDto>> getActiveSessions(
            @RequestHeader("X-User-Id") String userId) {

        log.info("Getting active sessions for user: {}", userId);

        List<AnalysisSession> sessions = analysisService.getActiveSessions(userId);

        List<AnalysisSessionDto> dtos = sessions.stream()
                .map(dtoMapper::toSessionDto)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping(path = "/frames")
    public ResponseEntity<List<AnalysisFrameDto>> getFrames() {
        List<AnalysisFrame> frames = analysisService.getFrames();
        List<AnalysisFrameDto> dtos = frames.stream()
                .map(dtoMapper::toFrameDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}
