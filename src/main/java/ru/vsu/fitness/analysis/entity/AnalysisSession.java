package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.AnalysisStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class AnalysisSession {
    @Id
    private UUID sessionId;
    private String userId;
    private UUID exerciseId;
    private String videoStreamId;
    @Enumerated(EnumType.STRING)
    private AnalysisStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AnalysisFrame> frames = new ArrayList<>();

    public void startAnalysis() {
        this.status = AnalysisStatus.ACTIVE;
        this.startTime = LocalDateTime.now();
        this.frames = new ArrayList<>();
    }

    public void pauseAnalysis() {
        this.status = AnalysisStatus.PAUSED;
    }

    public void completeAnalysis() {
        this.status = AnalysisStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == AnalysisStatus.ACTIVE;
    }
}
