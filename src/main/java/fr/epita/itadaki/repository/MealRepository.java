package fr.epita.itadaki.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.epita.itadaki.entity.MealEntity;

public interface MealRepository extends JpaRepository<MealEntity, String> {

	List<MealEntity> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
			LocalDateTime start, LocalDateTime end);

	@Query("""
			select meal.id as id, meal.legacyAnalysisJson as legacyAnalysisJson
			from MealEntity meal
			where meal.legacyAnalysisJson is not null and meal.analysis is null
			""")
	List<LegacyAnalysisRow> findLegacyAnalyses();

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update MealEntity meal set meal.legacyAnalysisJson = null where meal.id = :id")
	void clearLegacyAnalysisJson(@Param("id") String id);

	interface LegacyAnalysisRow {

		String getId();

		String getLegacyAnalysisJson();
	}
}
