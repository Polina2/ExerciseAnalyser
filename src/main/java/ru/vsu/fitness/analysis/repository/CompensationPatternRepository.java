package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;

import java.util.List;
import java.util.UUID;

@Repository
public interface CompensationPatternRepository extends JpaRepository<CompensationPattern, UUID> {
    List<CompensationPattern> findByDeviationType(DeviationType type);
}
