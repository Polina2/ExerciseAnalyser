package ru.vsu.fitness.analysis.service;

import ru.vsu.fitness.analysis.entity.Deviation;
import ru.vsu.fitness.analysis.entity.ErrorRule;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;

import java.util.List;

public interface ErrorDetectionService {
    boolean isCriticalError(Deviation deviation, String exerciseType);
    SeverityLevel evaluateSeverity(Deviation deviation, String userExperienceLevel);
    List<ErrorRule> getApplicableRules(String exerciseType);
    boolean exceedsThreshold(Deviation deviation);
    boolean requiresImmediateFeedback(Deviation deviation);
}
