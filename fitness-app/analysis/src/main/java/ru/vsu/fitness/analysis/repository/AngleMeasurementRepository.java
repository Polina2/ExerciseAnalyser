package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.AngleMeasurement;

import java.util.UUID;

@Repository
public interface AngleMeasurementRepository extends JpaRepository<AngleMeasurement, UUID> {
}
