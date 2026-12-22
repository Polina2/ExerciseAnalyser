package ru.vsu.fitness.analysis.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vsu.fitness.analysis.entity.AnalysisResult;
import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.entity.Deviation;
import ru.vsu.fitness.analysis.service.FeedbackGenerationService;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class PersonalizedFeedbackService implements FeedbackGenerationService {
    @Override
    public String generateRealTimeFeedback(Deviation deviation, String userLevel) {
        StringBuilder feedback = new StringBuilder();

        switch (deviation.getType()) {
            case ANGLE:
                feedback.append("Угол сустава отклоняется от эталона на ");
                feedback.append(String.format("%.1f", deviation.getDeviationValue()));
                feedback.append(" градусов. ");
                break;
            case POSITION:
                feedback.append("Положение тела не соответствует эталону. ");
                break;
            case TIMING:
                feedback.append("Темп выполнения нарушен. ");
                break;
            case SEQUENCE:
                feedback.append("Последовательность движений нарушена. ");
                break;
        }

        if ("beginner".equals(userLevel)) {
            feedback.append("Постарайтесь медленно повторить движение.");
        } else if ("intermediate".equals(userLevel)) {
            feedback.append("Скорректируйте технику выполнения.");
        } else {
            feedback.append("Обратите внимание на технику.");
        }

        return feedback.toString();
    }

    @Override
    public List<String> generateCorrectionSteps(CompensationPattern pattern) {
        List<String> steps = new ArrayList<>();

        steps.add("1. Остановите выполнение упражнения");
        steps.add("2. " + pattern.getCorrectionGuidance());
        steps.add("3. Проверьте положение тела перед зеркалом");
        steps.add("4. Начните выполнение заново с правильной техникой");

        return steps;
    }

    @Override
    public String formatFeedbackForChannel(String feedback, String channel) {
        return switch (channel) {
            case "websocket" -> "{\"type\": \"feedback\", \"message\": \"" + feedback + "\"}";
            case "email" -> "Уведомление об ошибке: " + feedback;
            case "push" -> feedback;
            default -> feedback;
        };
    }

    @Override
    public String generateDetailedReport(AnalysisResult result) {
        StringBuilder report = new StringBuilder();

        report.append("=== ОТЧЕТ ПО АНАЛИЗУ УПРАЖНЕНИЯ ===\n\n");
        report.append("Общая оценка: ").append(String.format("%.1f", result.getOverallScore())).append("/100\n");
        report.append("Ошибок: ").append(result.getErrors().size()).append("\n\n");

        if (!result.getErrors().isEmpty()) {
            report.append("ОШИБКИ:\n");
            result.getErrors().forEach(error -> {
                report.append("- ").append(error.getType()).append(": ");
                report.append(error.getDeviationValue()).append("\n");
            });
            report.append("\n");
        }

        report.append("РЕКОМЕНДАЦИИ:\n");
        result.getCompensationPatterns().forEach(pattern -> {
            report.append("- ").append(pattern.getRootCause()).append("\n");
            report.append("  ").append(pattern.getCorrectionGuidance()).append("\n");
        });

        return report.toString();
    }

    @Override
    public List<String> getRecommendations(AnalysisResult result) {
        List<String> recommendations = new ArrayList<>();

        if (result.getOverallScore() < 50) {
            recommendations.add("Рекомендуется повторить базовую технику упражнения");
        }

        if (result.getErrors().size() > 3) {
            recommendations.add("Обратитесь к тренеру для коррекции техники");
        }

        result.getCompensationPatterns().forEach(pattern -> {
            recommendations.add(pattern.getCorrectionGuidance());
        });

        return recommendations;
    }
}
