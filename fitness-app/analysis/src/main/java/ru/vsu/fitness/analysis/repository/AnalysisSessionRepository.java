package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.AnalysisSession;
import ru.vsu.fitness.analysis.entity.enums.AnalysisStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AnalysisSessionRepository extends JpaRepository<AnalysisSession, UUID> {
    Optional<AnalysisSession> findBySessionId(UUID sessionId);

    @Query("SELECT s FROM AnalysisSession s WHERE s.userId = :userId AND s.startTime BETWEEN :from AND :to")
    List<AnalysisSession> findByUserAndPeriod(
            @Param("userId") String userId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    List<AnalysisSession> findByStatus(AnalysisStatus status);

    @Query("SELECT s FROM AnalysisSession s WHERE s.userId = :userId AND s.status = 'ACTIVE'")
    List<AnalysisSession> findActiveSessionsByUser(@Param("userId") String userId);
}
