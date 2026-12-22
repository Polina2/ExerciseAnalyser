package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Deviation {
    @Id
    private UUID deviationId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id")
    private AnalysisResult result;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "frame_id")
    private AnalysisFrame frame;
    @Enumerated(EnumType.STRING)
    private DeviationType type;

    private String affectedPoint1;

    private String affectedPoint2;
    private Float deviationValue;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private ErrorRule errorRule;
}