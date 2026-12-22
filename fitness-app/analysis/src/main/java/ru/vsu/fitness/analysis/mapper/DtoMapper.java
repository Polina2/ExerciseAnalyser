package ru.vsu.fitness.analysis.mapper;

import org.springframework.stereotype.Component;
import ru.vsu.fitness.analysis.dto.AnalysisFrameDto;
import ru.vsu.fitness.analysis.dto.AnalysisResultDto;
import ru.vsu.fitness.analysis.dto.AnalysisSessionDto;
import ru.vsu.fitness.analysis.dto.CompensationPatternDto;
import ru.vsu.fitness.analysis.entity.AnalysisFrame;
import ru.vsu.fitness.analysis.entity.AnalysisResult;
import ru.vsu.fitness.analysis.entity.AnalysisSession;
import ru.vsu.fitness.analysis.entity.CompensationPattern;

import java.util.stream.Collectors;

@Component
public class DtoMapper {
    public AnalysisSessionDto toSessionDto(AnalysisSession session) {
        return AnalysisSessionDto.builder()
                .sessionId(session.getSessionId())
                .userId(session.getUserId())
                .exerciseId(session.getExerciseId())
                .status(session.getStatus())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .build();
    }

    public AnalysisResultDto toResultDto(AnalysisResult result) {
        return AnalysisResultDto.builder()
                .resultId(result.getResultId())
                .sessionId(result.getSessionId())
                .overallScore(result.getOverallScore())
                .errorsCount(result.getErrors().size())
                .summaryFeedback(result.getSummaryFeedback())
                .generatedAt(result.getGeneratedAt())
                .patterns(result.getCompensationPatterns().stream()
                        .map(this::toPatternDto)
                        .collect(Collectors.toList()))
                .build();
    }

    public CompensationPatternDto toPatternDto(CompensationPattern pattern) {
        return CompensationPatternDto.builder()
                .patternId(pattern.getPatternId())
                .rootCause(pattern.getRootCause())
                .correctionGuidance(pattern.getCorrectionGuidance())
                .deviationType(pattern.getPrimaryDeviation().getType().name())
                .build();
    }

    public AnalysisFrameDto toFrameDto(AnalysisFrame frame) {
        return AnalysisFrameDto.builder()
                .frameId(frame.getFrameId())
                .frameNumber(frame.getFrameNumber())
                .similarityScore(frame.getSimilarityScore())
                .timestamp(frame.getTimestamp())
                .build();
    }
}
