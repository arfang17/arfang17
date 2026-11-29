import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../api/api_client.dart';
import '../api/models.dart';

/// Stockage du jeton (abstrait pour pouvoir le remplacer dans les tests).
abstract class TokenStore {
  Future<String?> read();
  Future<void> write(String token);
  Future<void> clear();
}

class SecureTokenStore implements TokenStore {
  static const _key = 'access_token';
  final _storage = const FlutterSecureStorage();

  @override
  Future<String?> read() => _storage.read(key: _key);
  @override
  Future<void> write(String token) => _storage.write(key: _key, value: token);
  @override
  Future<void> clear() => _storage.delete(key: _key);
}

/// État de session : utilisateur connecté ou visiteur.
class AuthController extends ChangeNotifier {
  AuthController(this.api, this._store);

  final ApiClient api;
  final TokenStore _store;

  UserProfile? user;
  bool get isAuthenticated => user != null;

  /// Restaure la session au démarrage si un jeton valide est stocké.
  Future<void> restore() async {
    final token = await _store.read();
    if (token == null) return;
    api.token = token;
    try {
      user = await api.me();
    } on ApiException {
      await logout();
    }
    notifyListeners();
  }

  Future<void> login(String identifier, String password) async {
    final res = await api.login(identifier, password);
    await _open(res.token, res.user);
  }

  Future<void> register({
    required String accountType,
    String? firstName,
    String? lastName,
    String? companyName,
    required String phone,
    String? email,
    required String password,
    required bool acceptTerms,
  }) async {
    final res = await api.register(
      accountType: accountType,
      firstName: firstName,
      lastName: lastName,
      companyName: companyName,
      phone: phone,
      email: email,
      password: password,
      acceptTerms: acceptTerms,
    );
    await _open(res.token, res.user);
  }

  Future<void> logout() async {
    api.token = null;
    user = null;
    await _store.clear();
    notifyListeners();
  }

  Future<void> _open(String token, UserProfile profile) async {
    api.token = token;
    user = profile;
    await _store.write(token);
    notifyListeners();
  }
}
