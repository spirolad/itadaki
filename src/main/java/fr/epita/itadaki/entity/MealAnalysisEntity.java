package fr.epita.itadaki.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import fr.epita.itadaki.model.FoodAnalysisResponse;

@Entity
@Table(name = "meal_analyses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealAnalysisEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "meal_id", nullable = false, unique = true)
	private MealEntity meal;

	@Column(nullable = false)
	private int totalEstimatedCalories;

	@Column(nullable = false)
	private int totalEstimatedFatGrams;

	@Column(nullable = false)
	private int totalEstimatedCarbohydrateGrams;

	@Column(nullable = false)
	private int totalEstimatedProteinGrams;

	@Column(nullable = false)
	private boolean caloriesAreEstimates;

	@Column(nullable = false)
	private boolean macrosAreEstimates;

	private Boolean isMealBalanced;

	@Lob
	@Column(nullable = false)
	private String balanceAssessment;

	@Lob
	@Column(nullable = false)
	private String goalAssessment;

	@OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<FoodEstimateEntity> foods = new ArrayList<>();

	public MealAnalysisEntity(MealEntity meal, FoodAnalysisResponse response) {
		this.meal = meal;
		updateFrom(response);
	}

	public void updateFrom(FoodAnalysisResponse response) {
		this.totalEstimatedCalories = response.totalEstimatedCalories();
		this.totalEstimatedFatGrams = response.totalEstimatedFatGrams();
		this.totalEstimatedCarbohydrateGrams = response.totalEstimatedCarbohydrateGrams();
		this.totalEstimatedProteinGrams = response.totalEstimatedProteinGrams();
		this.caloriesAreEstimates = response.caloriesAreEstimates();
		this.macrosAreEstimates = response.macrosAreEstimates();
		this.isMealBalanced = response.isMealBalanced();
		this.balanceAssessment = response.balanceAssessment();
		this.goalAssessment = response.goalAssessment();
		this.foods.clear();
		for (FoodAnalysisResponse.FoodEstimate food : response.foods()) {
			this.foods.add(new FoodEstimateEntity(this, food));
		}
	}

	public FoodAnalysisResponse toResponse() {
		return new FoodAnalysisResponse(
				foods.stream().map(FoodEstimateEntity::toResponse).toList(),
				totalEstimatedCalories,
				totalEstimatedFatGrams,
				totalEstimatedCarbohydrateGrams,
				totalEstimatedProteinGrams,
				caloriesAreEstimates,
				macrosAreEstimates,
				isMealBalanced,
				balanceAssessment,
				goalAssessment);
	}
}
