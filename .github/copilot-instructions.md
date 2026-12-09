# Copilot instructions

## Build and test

The backend uses Java 25 and the Maven wrapper from the repository root:

```bash
./mvnw spring-boot:run
./mvnw package
./mvnw test
./mvnw -Dtest=ItadakiApplicationTests#contextLoads test
```

The last command runs one JUnit test method. There is no configured lint command.

The frontend requires Node.js 24+ and npm. From `frontend/`:

```bash
npm install
npm start
npm run build
```

The Angular dev server runs at `http://localhost:4200` and proxies `/api` to the backend at `http://localhost:8080`. `npm test` maps to `ng test`, but `angular.json` currently has no test target.

## Architecture

The application analyzes meal photos and keeps a correctable meal history. The Angular standalone UI is in `frontend/src/app`: `FoodAnalysisComponent` coordinates uploads, results, history, and corrections; smaller upload/result/history components communicate through inputs and outputs. `FoodAnalysisService` owns typed HTTP calls to `/api/v1`.

The Spring Boot API is under `src/main/java/fr/epita/itadaki`. `FoodAnalysisController` delegates to services. `FoodAnalysisServiceImpl` validates uploaded image size, declared type, and file signature before invoking `FoodImageAnalyzerService`; `SpringAiFoodImageAnalyzerService` implements that boundary with Spring AI structured responses. `MealHistoryServiceImpl` stores meal data through `MealRepository` and maps persistence entities to response models. `MealEntity` persists the image as Base64 and the analysis as JSON. Corrections recalculate nutrition totals and reassess the meal rather than trusting client-supplied totals. `FoodAnalysisExceptionHandler` maps domain exceptions to API errors.

## Repository conventions

- Keep backend HTTP handling in controllers and business rules in service implementations; service interfaces define the controller-facing boundaries.
- Use Java records for API request/response models. JPA entities are mutable persistence models; use Lombok for routine entity boilerplate while keeping explicit constructors or methods where they enforce initialization or state changes.
- Keep analysis and correction values validated and normalized in the backend before persistence. Domain errors use the existing exception types and centralized exception handler.
- Frontend components are standalone and use `ChangeDetectionStrategy.OnPush`; shared API calls belong in the injectable service, and components exchange UI state with inputs, outputs, and signals.
- Visible frontend copy and locale are French (`fr-FR`).
