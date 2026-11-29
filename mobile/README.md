# BTP Location — application mobile (Flutter)

Application mobile de recherche et de publication de matériel BTP, branchée sur l'API Spring Boot du dossier `../backend`.

## Lancer

```bash
flutter pub get
# Émulateur Android (l'API locale est joignable via 10.0.2.2) :
flutter run
# Appareil physique ou iOS : indiquer l'adresse de l'API
flutter run --dart-define=API_BASE_URL=http://192.168.1.20:8080
```

## Structure

- `lib/config.dart` : URL de l'API (`--dart-define=API_BASE_URL=...`).
- `lib/api/` : client HTTP (`ApiClient`) et modèles JSON.
- `lib/auth/` : session (`AuthController`), jeton JWT conservé dans le stockage sécurisé.
- `lib/screens/` : liste des équipements (accueil, accessible aux visiteurs), connexion, inscription.

## Tests

```bash
flutter analyze
flutter test
```
