# Inset — Frontend Angular 19

Application Standalone, avec des feuilles de style CSS, Bootstrap 5, Bootstrap Icons et le rendu côté serveur (SSR).

## Installation

Utiliser Node.js 22, puis exécuter depuis ce dossier :

```powershell
npm install
npm start
```

Les versions locales d'Angular CLI et d'Angular sont déclarées dans `package.json`. Aucune installation globale du CLI n'est nécessaire. Le premier `npm install` nécessite un accès au registre NPM et génère `package-lock.json`, à inclure dans le commit après installation.

L'application démarre sur `http://localhost:4200`. Les routes `/home` et `/products` utilisent des composants Standalone. La route vide et les routes inconnues redirigent vers `/home`.

## État de cette étape

- Configuration Angular 19, TypeScript strict, Bootstrap et Bootstrap Icons.
- Page d'accueil responsive et navigation avec `routerLink`, `routerLinkActive` et `router-outlet`.
- Structure de la page produits, à compléter avec le catalogue HTTP à l'étape suivante.
- `HttpClient` configuré avec Fetch, locale française et hydratation côté navigateur.
- Rendu SSR à la requête : le backend n'est pas nécessaire pendant la compilation.

Le backend Spring Boot se lance depuis le dossier parent et écoute sur le port 8083. Voir le [README du dépôt](../README.md) pour les routes de l'API.

## Compilation et SSR

```powershell
npm run build
npm run serve:ssr:inset-app
```

Le serveur SSR de production écoute par défaut sur `http://localhost:4000`. Pour utiliser le port du TP :

```powershell
$env:PORT = '4200'
npm run serve:ssr:inset-app
```

## Organisation

```text
src/
  app/
    home/                     Page d'accueil
    products/                 Structure de la page produits
    app.component.*           Navigation et mise en page communes
    app.config.ts             Providers du navigateur
    app.config.server.ts      Providers SSR
    app.routes.ts             Routes de l'application
    app.routes.server.ts      Modes de rendu des routes
  main.ts                     Démarrage dans le navigateur
  main.server.ts              Démarrage SSR avec BootstrapContext
  server.ts                   Serveur Express
  styles.css                  Bootstrap, icônes et styles globaux
```
