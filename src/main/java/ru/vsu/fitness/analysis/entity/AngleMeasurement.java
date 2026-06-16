package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AngleMeasurement {
    private UUID angleId;
    private String angleName;
    private Float value;
    private KeyPointPosition position;
}
