package fr.epita.itadaki.exception;

public class FoodAnalysisProviderException extends RuntimeException {

	public FoodAnalysisProviderException(String message) {
		super(message);
	}

	public FoodAnalysisProviderException(String message, Throwable cause) {
		super(message, cause);
	}
}
