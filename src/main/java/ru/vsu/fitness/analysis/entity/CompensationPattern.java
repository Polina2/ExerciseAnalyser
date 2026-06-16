package ru.vsu.fitness.analysis.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class CompensationPattern {
    @Id
    private UUID patternId;
    @OneToOne
    private Deviation primaryDeviation;
    @ManyToMany
    private List<Deviation> compensatoryDeviations;
    private String rootCause;
    private String correctionGuidance;
}
