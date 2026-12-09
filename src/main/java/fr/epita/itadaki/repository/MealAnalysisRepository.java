package fr.epita.itadaki.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.epita.itadaki.entity.MealAnalysisEntity;

public interface MealAnalysisRepository extends JpaRepository<MealAnalysisEntity, Long> {
}
