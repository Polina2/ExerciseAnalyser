package ru.vsu.fitness.analysis.entity;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AngleMeasurement {
    private String angleName;
    private Float value;
    private List<String> involvedPoints;
}
