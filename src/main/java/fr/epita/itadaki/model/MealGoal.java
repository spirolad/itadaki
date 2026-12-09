package fr.epita.itadaki.model;

public enum MealGoal {
	BALANCED_EATING(
			"Manger équilibré",
			"Privilégie la variété, les légumes, une source de protéines, des féculents et des matières grasses de qualité."),
	WEIGHT_LOSS(
			"Perte de poids",
			"Donne un retour prudent axé sur la satiété, les légumes, les protéines et la densité énergétique, sans conseiller de restriction extrême."),
	MUSCLE_GAIN(
			"Prise de masse",
			"Donne un retour axé sur les apports énergétiques, les protéines et les glucides utiles à l’entraînement, sans promettre de résultat."),
	MAINTENANCE(
			"Maintien du poids",
			"Donne un retour axé sur un repas nourrissant et varié, adapté au maintien, sans supposer de besoins individuels.");

	private final String label;
	private final String guidance;

	MealGoal(String label, String guidance) {
		this.label = label;
		this.guidance = guidance;
	}

	public String label() {
		return label;
	}

	public String guidance() {
		return guidance;
	}
}
