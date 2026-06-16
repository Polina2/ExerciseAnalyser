package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Entity
public class AnalysisFrame {
    @Id
    private UUID frameId;
    private Integer frameNumber;
    private Instant timestamp;
    private PoseData detectedPose;
    private PoseData referencePose;
    @OneToMany
    private List<Deviation> deviations;
    private Float similarityScore;

    public AnalysisFrame(Integer frameNumber) {
        this.frameId = UUID.randomUUID();
        this.frameNumber = frameNumber;
        this.timestamp = Instant.now();
        this.deviations = new ArrayList<>();
    }
}
