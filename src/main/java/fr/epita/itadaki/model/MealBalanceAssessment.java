package fr.epita.itadaki.model;

public record MealBalanceAssessment(
		Boolean isMealBalanced,
		String balanceAssessment,
		String goalAssessment) {
}
