# Itadaki

Itadaki est une application web qui analyse une photo de repas, estime les aliments et leurs valeurs nutritionnelles, puis conserve les repas dans un historique hebdomadaire modifiable. L’analyse est fournie par Spring AI et un modèle compatible OpenAI. Les évaluations et conseils sont en français.

## Architecture

Le dépôt contient deux applications lancées séparément :

- `frontend` est une interface Angular standalone avec Tailwind CSS. `FoodAnalysisComponent` orchestre l’envoi de photos, les résultats, l’historique et les corrections. Les composants d’envoi, de résultat et d’historique communiquent par entrées et sorties; `FoodAnalysisService` centralise les appels HTTP.
- `src/main/java/fr/epita/itadaki` est une API Spring Boot. `FoodAnalysisController` expose les routes HTTP, les services portent la logique métier et `SpringAiFoodImageAnalyzerService` appelle le modèle pour l’analyse et la réévaluation après correction.

La persistance est relationnelle : un `MealEntity` possède une analyse `MealAnalysisEntity`, qui contient les estimations sous forme de `FoodEstimateEntity`. Les modèles exposés par l’API sont des records distincts des entités JPA. Les repas conservent aussi l’image source et l’objectif choisi.

## Schéma UML

Parcours des requêtes à partir du contrôleur jusqu’à l’analyse et à la persistance. Les exceptions et l’interface utilisateur sont omises.

```mermaid
classDiagram
    direction LR

    class FoodAnalysisController {
        +analyze(image, goal)
        +getWeek(date)
        +getMeal(id)
        +getMealImage(id)
        +correctMeal(id, correction)
    }
    interface FoodAnalysisService
    interface MealHistoryService
    interface FoodImageAnalyzerService
    class FoodAnalysisServiceImpl {
        +analyze(image, goal)
    }
    class MealHistoryServiceImpl {
        +save(image, analysis, goal)
        +getWeek(date)
        +correct(id, foods)
    }
    class SpringAiFoodImageAnalyzerService {
        +analyze(image, goal)
        +assessBalance(analysis, goal)
    }
    class MealRepository
    class MealEntity
    class MealAnalysisEntity
    class FoodEstimateEntity
    class MealGoal

    FoodAnalysisController --> FoodAnalysisService : analyse
    FoodAnalysisController --> MealHistoryService : historique / détails / correction
    FoodAnalysisServiceImpl ..|> FoodAnalysisService
    MealHistoryServiceImpl ..|> MealHistoryService
    SpringAiFoodImageAnalyzerService ..|> FoodImageAnalyzerService
    FoodAnalysisServiceImpl --> FoodImageAnalyzerService : valide puis analyse l’image
    FoodAnalysisServiceImpl --> MealHistoryService : enregistre le résultat
    MealHistoryServiceImpl --> MealRepository : charge / persiste le repas
    MealHistoryServiceImpl --> FoodImageAnalyzerService : réévalue après correction
    MealHistoryServiceImpl --> MealEntity : met à jour la correction
    MealRepository ..> MealEntity : persistance
    MealEntity "1" *-- "1" MealAnalysisEntity : analysis
    MealAnalysisEntity "1" *-- "0..*" FoodEstimateEntity : foods
    MealEntity --> MealGoal : objectif
```

## Démarrage local

Prérequis : Java 25, Node.js 24+ et npm.

Dans un terminal, depuis la racine, démarrer l’API :

```bash
./mvnw spring-boot:run
```

Dans un autre terminal, démarrer l’interface :

```bash
cd frontend
npm install
npm start
```

L’interface est disponible à `http://localhost:4200`. Son serveur de développement relaie `/api` vers l’API sur `http://localhost:8080`. Voir aussi le [guide du frontend](../frontend/README.md).

## Configuration

La configuration Spring se trouve dans `src/main/resources/application.properties`. Les variables d’environnement disponibles incluent :

| Variable | Rôle | Valeur par défaut |
| --- | --- | --- |
| `GROQ_VISION_MODEL` | Modèle utilisé pour l’analyse d’image | `qwen/qwen3.8-27b` |
| `FOOD_ANALYSIS_MAX_IMAGE_SIZE` | Taille maximale de l’image | `10MB` |
| `FOOD_ANALYSIS_MAX_REQUEST_SIZE` | Taille maximale de la requête multipart | `11MB` |
| `DATABASE_URL` | URL JDBC | `jdbc:h2:file:./data/itadaki;DB_CLOSE_ON_EXIT=FALSE` |
| `DATABASE_USERNAME` | Utilisateur de la base | `sa` |
| `DATABASE_PASSWORD` | Mot de passe de la base | vide |

Le fournisseur d’analyse se configure avec `spring.ai.openai.api-key` et `spring.ai.openai.base-url`. Fournissez la clé par votre configuration d’environnement et ne la commitez pas.

## API

Consultez la documentation interactive Swagger à [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) lorsque l’API est démarrée.
