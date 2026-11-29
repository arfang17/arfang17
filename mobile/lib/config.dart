/// URL de l'API Spring Boot.
///
/// Par défaut : `http://10.0.2.2:8080` (l'hôte vu depuis l'émulateur Android).
/// À surcharger au lancement, par exemple :
/// `flutter run --dart-define=API_BASE_URL=http://192.168.1.20:8080`
const String apiBaseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080',
);
