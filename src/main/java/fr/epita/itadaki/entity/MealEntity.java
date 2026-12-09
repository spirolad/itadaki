package fr.epita.itadaki.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import fr.epita.itadaki.model.MealGoal;

@Entity
@Table(name = "meals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealEntity {

	@Id
	@Column(nullable = false, updatable = false, length = 36)
	private String id;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	private LocalDateTime correctedAt;

	@Column(nullable = false, length = 100)
	private String imageContentType;

	@Lob
	@Column(nullable = false)
	private String imageBase64;

	@Lob
	@Column(nullable = false)
	private String analysisJson;

	@Enumerated(EnumType.STRING)
	@Column(length = 32)
	private MealGoal goal;

	public MealEntity(String imageContentType, String imageBase64, String analysisJson, MealGoal goal) {
		this.id = UUID.randomUUID().toString();
		this.createdAt = LocalDateTime.now();
		this.imageContentType = imageContentType;
		this.imageBase64 = imageBase64;
		this.analysisJson = analysisJson;
		this.goal = goal;
	}

	public MealGoal getGoal() {
		return goal == null ? MealGoal.BALANCED_EATING : goal;
	}

	public void correctAnalysis(String analysisJson) {
		this.analysisJson = analysisJson;
		this.correctedAt = LocalDateTime.now();
	}
}
