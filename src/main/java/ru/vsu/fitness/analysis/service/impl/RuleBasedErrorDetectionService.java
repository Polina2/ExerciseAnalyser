package ru.vsu.fitness.analysis.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.vsu.fitness.analysis.entity.Deviation;
import ru.vsu.fitness.analysis.entity.ErrorRule;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;
import ru.vsu.fitness.analysis.repository.ErrorRuleRepository;
import ru.vsu.fitness.analysis.service.ErrorDetectionService;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleBasedErrorDetectionService implements ErrorDetectionService {
    private final ErrorRuleRepository ruleRepository;

    @Override
    public boolean isCriticalError(Deviation deviation, String exerciseType) {
        SeverityLevel severity = evaluateSeverity(deviation, "beginner");
        return severity == SeverityLevel.CRITICAL;
    }

    @Override
    public SeverityLevel evaluateSeverity(Deviation deviation, String userExperienceLevel) {
        float deviationRatio = deviation.getDeviationValue() / deviation.getErrorRule().getThreshold();

        if (deviationRatio > 3.0f) {
            return SeverityLevel.CRITICAL;
        } else if (deviationRatio > 2.0f) {
            return SeverityLevel.HIGH;
        } else if (deviationRatio > 1.5f) {
            return SeverityLevel.MEDIUM;
        } else {
            return SeverityLevel.LOW;
        }
    }

    @Override
    public List<ErrorRule> getApplicableRules(String exerciseType) {
        return ruleRepository.findByExerciseType(exerciseType);
    }

    @Override
    public boolean exceedsThreshold(Deviation deviation) {
        return deviation.getDeviationValue() > deviation.getErrorRule().getThreshold();
    }

    @Override
    public boolean requiresImmediateFeedback(Deviation deviation) {
        return deviation.getErrorRule().getSeverityLevel() == SeverityLevel.HIGH ||
                deviation.getErrorRule().getSeverityLevel() == SeverityLevel.CRITICAL;
    }
}
