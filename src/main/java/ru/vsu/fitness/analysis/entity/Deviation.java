package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;
import ru.vsu.fitness.analysis.entity.enums.SeverityLevel;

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
    private DeviationType type;
    private KeyPointPosition affectedPoint1;
    private KeyPointPosition affectedPoint2;
    private Float deviationValue;
    private ErrorRule errorRule;
}