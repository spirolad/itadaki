export const MEAL_GOALS = [
  {
    value: 'BALANCED_EATING',
    label: 'Manger équilibré',
    description: 'Variété et équilibre général',
  },
  {
    value: 'WEIGHT_LOSS',
    label: 'Perte de poids',
    description: 'Satiété et densité énergétique',
  },
  {
    value: 'MUSCLE_GAIN',
    label: 'Prise de masse',
    description: 'Énergie et protéines',
  },
  {
    value: 'MAINTENANCE',
    label: 'Maintien du poids',
    description: 'Repas nourrissant et varié',
  },
] as const;

export type MealGoal = (typeof MEAL_GOALS)[number]['value'];

export function mealGoalLabel(goal: MealGoal): string {
  return MEAL_GOALS.find((option) => option.value === goal)?.label ?? 'Manger équilibré';
}
