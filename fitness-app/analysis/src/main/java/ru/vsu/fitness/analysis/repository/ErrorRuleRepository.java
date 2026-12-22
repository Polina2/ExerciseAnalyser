package ru.vsu.fitness.analysis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vsu.fitness.analysis.entity.ErrorRule;

import java.util.List;
import java.util.UUID;

@Repository
public interface ErrorRuleRepository extends JpaRepository<ErrorRule, UUID> {
    List<ErrorRule> findByExerciseType(String exerciseType);

    ErrorRule findByRuleId(UUID ruleId);
}
