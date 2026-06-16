package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class AngleMeasurement {
    @Id
    private UUID angleId;
    private String angleName;
    private Float value;
    @OneToOne
    private KeyPointPosition position;
}
