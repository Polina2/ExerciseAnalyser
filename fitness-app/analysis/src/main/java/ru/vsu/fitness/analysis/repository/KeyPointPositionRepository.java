package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.KeyPointPosition;

import java.util.UUID;

@Repository
public interface KeyPointPositionRepository extends JpaRepository<KeyPointPosition, UUID> {
}
