# Schéma de la base de données

Le schéma relationnel est défini par les entités JPA du package `fr.epita.itadaki.entity`.

```mermaid
erDiagram
    MEALS ||--o| MEAL_ANALYSES : "possède"
    MEAL_ANALYSES ||--o{ FOOD_ESTIMATES : "contient"

    MEALS {
        varchar id PK "UUID, 36 caractères"
        datetime created_at
        datetime corrected_at "nullable"
        varchar image_content_type
        clob image_base64
        varchar goal "enum MealGoal, nullable"
    }

    MEAL_ANALYSES {
        bigint id PK "identity"
        varchar meal_id FK "unique"
        int total_estimated_calories
        int total_estimated_fat_grams
        int total_estimated_carbohydrate_grams
        int total_estimated_protein_grams
        boolean calories_are_estimates
        boolean macros_are_estimates
        boolean is_meal_balanced "nullable"
        clob balance_assessment
        clob goal_assessment
    }

    FOOD_ESTIMATES {
        bigint id PK "identity"
        bigint analysis_id FK
        varchar name "200 caractères maximum"
        int estimated_calories
        int estimated_fat_grams
        int estimated_carbohydrate_grams
        int estimated_protein_grams
    }
```

`MEAL_ANALYSES.meal_id` est une clé étrangère unique : une analyse appartient à un seul repas et un repas a au plus une analyse en base. L’application crée l’analyse avec le repas. Chaque estimation appartient à une analyse; les relations JPA suppriment les estimations quand l’analyse est remplacée ou supprimée.

L’image originale reste encodée en Base64 dans `MEALS.image_base64`. Les analyses et chaque aliment estimé sont stockés dans leurs propres tables; les totaux et évaluations sont conservés dans `MEAL_ANALYSES`.
