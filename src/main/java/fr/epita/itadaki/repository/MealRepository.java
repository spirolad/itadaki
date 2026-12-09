package fr.epita.itadaki.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.epita.itadaki.entity.MealEntity;

public interface MealRepository extends JpaRepository<MealEntity, String> {

	List<MealEntity> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
			LocalDateTime start, LocalDateTime end);
}
