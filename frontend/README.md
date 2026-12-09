# Itadaki — frontend

Interface Angular standalone stylée avec Tailwind CSS pour envoyer une photo au service d’analyse du repas.

## Développement

Prérequis : Node.js 24+ et npm.

Depuis `frontend/` :

```bash
npm install
npm start
```

Ouvrir `http://localhost:4200`. Le serveur Angular relaie les appels `/api` vers
`http://localhost:8080`; l’API Spring Boot doit donc être démarrée séparément.

## Production

```bash
npm run build
```

Les fichiers compilés sont générés dans `dist/frontend/`.
