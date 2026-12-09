package fr.epita.itadaki.exception;

public class MealNotFoundException extends RuntimeException {

	public MealNotFoundException(String id) {
		super("Meal not found: " + id);
	}
}
