package ru.vsu.fitness.analysis.service;

import ru.vsu.fitness.analysis.entity.AnalysisResult;
import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.entity.Deviation;

import java.util.List;

public interface FeedbackGenerationService {
    String generateRealTimeFeedback(Deviation deviation, String userLevel);
    List<String> generateCorrectionSteps(CompensationPattern pattern);
    String formatFeedbackForChannel(String feedback, String channel);
    String generateDetailedReport(AnalysisResult result);
    List<String> getRecommendations(AnalysisResult result);
}
