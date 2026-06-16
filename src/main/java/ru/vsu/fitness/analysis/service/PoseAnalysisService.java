package ru.vsu.fitness.analysis.service;

import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.entity.Deviation;
import ru.vsu.fitness.analysis.entity.PoseData;
import ru.vsu.fitness.analysis.entity.enums.PoseType;

import java.util.List;

public interface PoseAnalysisService {
    PoseData extractPoseFromFrame(byte[] frameData);
    Float comparePoses(PoseData reference, PoseData detected);
    List<Deviation> detectDeviations(PoseData reference, PoseData detected);
    CompensationPattern identifyCompensationPattern(Deviation deviation);
    boolean isConfidenceAcceptable(Float confidenceScore, PoseType type);
}
