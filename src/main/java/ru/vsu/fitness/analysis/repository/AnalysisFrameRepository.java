package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.AnalysisFrame;

import java.util.List;
import java.util.UUID;

@Repository
public interface AnalysisFrameRepository extends JpaRepository<AnalysisFrame, UUID> {

}
