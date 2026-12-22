package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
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
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private AnalysisSession session;
    private Integer frameNumber;
    private Instant timestamp;
    @OneToOne
    private PoseData detectedPose;
    @OneToOne
    private PoseData referencePose;
    @OneToMany(mappedBy = "frame", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Deviation> deviations = new ArrayList<>();
    private Float similarityScore;

    public AnalysisFrame(Integer frameNumber) {
        this.frameId = UUID.randomUUID();
        this.frameNumber = frameNumber;
        this.timestamp = Instant.now();
        this.deviations = new ArrayList<>();
    }
}
