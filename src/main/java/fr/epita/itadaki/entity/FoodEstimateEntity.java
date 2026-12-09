package fr.epita.itadaki.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import fr.epita.itadaki.model.FoodAnalysisResponse;

@Entity
@Table(name = "food_estimates")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FoodEstimateEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "analysis_id", nullable = false)
	private MealAnalysisEntity analysis;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(nullable = false)
	private int estimatedCalories;

	@Column(nullable = false)
	private int estimatedFatGrams;

	@Column(nullable = false)
	private int estimatedCarbohydrateGrams;

	@Column(nullable = false)
	private int estimatedProteinGrams;

	public FoodEstimateEntity(MealAnalysisEntity analysis, FoodAnalysisResponse.FoodEstimate food) {
		this.analysis = analysis;
		this.name = food.name();
		this.estimatedCalories = food.estimatedCalories();
		this.estimatedFatGrams = food.estimatedFatGrams();
		this.estimatedCarbohydrateGrams = food.estimatedCarbohydrateGrams();
		this.estimatedProteinGrams = food.estimatedProteinGrams();
	}

	public FoodAnalysisResponse.FoodEstimate toResponse() {
		return new FoodAnalysisResponse.FoodEstimate(
				name,
				estimatedCalories,
				estimatedFatGrams,
				estimatedCarbohydrateGrams,
				estimatedProteinGrams);
	}
}
