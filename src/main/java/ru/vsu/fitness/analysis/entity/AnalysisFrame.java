package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisFrame {
    private UUID frameId;
    private Integer frameNumber;
    private Instant timestamp;
    private PoseData detectedPose;
    private PoseData referencePose;
    private List<Deviation> deviations;
    private Float similarityScore;

    public AnalysisFrame(Integer frameNumber) {
        this.frameId = UUID.randomUUID();
        this.frameNumber = frameNumber;
        this.timestamp = Instant.now();
        this.deviations = new ArrayList<>();
    }
}
