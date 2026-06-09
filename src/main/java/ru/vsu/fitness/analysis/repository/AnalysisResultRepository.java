package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.AnalysisResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, UUID> {
    Optional<AnalysisResult> findBySessionId(UUID sessionId);

    @Query("SELECT r FROM AnalysisResult r WHERE r.sessionId IN " +
            "(SELECT s.sessionId FROM AnalysisSession s WHERE s.userId = :userId AND s.exerciseId = :exerciseId)")
    List<AnalysisResult> findByUserAndExercise(
            @Param("userId") String userId,
            @Param("exerciseId") UUID exerciseId
    );

    @Query("SELECT r FROM AnalysisResult r WHERE r.sessionId IN " +
            "(SELECT s.sessionId FROM AnalysisSession s WHERE s.userId = :userId) " +
            "AND r.generatedAt >= :from")
    List<AnalysisResult> findWithErrors(
            @Param("userId") String userId,
            @Param("from") LocalDateTime from
    );
}
