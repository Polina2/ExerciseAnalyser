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
    @Enumerated(EnumType.STRING)
    private DeviationType type;
    @OneToOne
    private KeyPointPosition affectedPoint1;
    @OneToOne
    private KeyPointPosition affectedPoint2;
    private Float deviationValue;
    @OneToOne
    private ErrorRule errorRule;
}