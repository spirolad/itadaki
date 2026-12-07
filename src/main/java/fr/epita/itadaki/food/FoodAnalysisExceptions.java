package fr.epita.itadaki.food;

class InvalidFoodImageException extends RuntimeException {
	InvalidFoodImageException(String message) {
		super(message);
	}
}

class FoodImageTooLargeException extends RuntimeException {
	FoodImageTooLargeException(String message) {
		super(message);
	}
}

class FoodAnalysisProviderException extends RuntimeException {
	FoodAnalysisProviderException(String message) {
		super(message);
	}

	FoodAnalysisProviderException(String message, Throwable cause) {
		super(message, cause);
	}
}
