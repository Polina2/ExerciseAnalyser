package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.CompensationPattern;
import ru.vsu.fitness.analysis.entity.enums.DeviationType;

import java.util.List;
import java.util.UUID;

@Repository
public interface CompensationPatternRepository extends JpaRepository<CompensationPattern, UUID> {
    @Query("SELECT c FROM CompensationPattern c INNER JOIN Deviation d ON d = c.primaryDeviation " +
            "WHERE d.type = :type")
    List<CompensationPattern> findByDeviationType(@Param("type") DeviationType type);
}
