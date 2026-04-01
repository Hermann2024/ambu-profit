# ProfitAmbu Mobile

Application mobile Expo pour iOS et Android, se connectant au meme backend que le dashboard web.

## Demarrage

Prerequis:
`Node 20` ou `Node 22`. Evite `Node 24` pour Expo sur ce projet.

1. Installer les dependances:
   `npm install`
2. Configurer l'URL API:
   copier `.env.example` vers `.env`
3. Verifier que `auth-service` est configure avec `AUTH_LOGIN_EMAIL`, `AUTH_LOGIN_PASSWORD` et `JWT_SECRET`
4. Lancer Expo:
   `npm run start`

Le `.env` local ne contient que l'URL de la gateway:

`EXPO_PUBLIC_API_URL=http://192.168.1.23:8080/api`

Si l'IP de ta machine change, mets-la a jour avant de tester sur un vrai telephone. Les identifiants sont saisis directement dans l'app mobile a l'ecran de connexion.

## URL API locale

Sur un telephone ou un emulateur, `localhost` ne pointe pas vers ton PC. Utilise l'IP locale de ta machine, par exemple:

`EXPO_PUBLIC_API_URL=http://192.168.1.20:8080/api`

## Publication

- iOS: renseigner le compte Apple Developer et publier via EAS ou Xcode.
- Android: renseigner le compte Google Play Console et generer un build `aab`.
- Les badges web dans le frontend utilisent `NEXT_PUBLIC_APP_STORE_URL` et `NEXT_PUBLIC_PLAY_STORE_URL`.

## Builds EAS

Connexion Expo:
`npx eas login`

Build Android:
`npm run eas:build:android`

Build iOS:
`npm run eas:build:ios`

Soumission Android:
`npm run eas:submit:android`

Soumission iOS:
`npm run eas:submit:ios`

Avant soumission finale, remplace dans `eas.json` la valeur `ios.ascAppId` par l'identifiant reel App Store Connect.
