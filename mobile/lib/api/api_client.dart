import 'dart:convert';

import 'package:http/http.dart' as http;

import 'models.dart';

class ApiException implements Exception {
  final int statusCode;
  final String message;
  final Map<String, String> fieldErrors;

  ApiException(this.statusCode, this.message, [this.fieldErrors = const {}]);

  @override
  String toString() => message;
}

/// Client HTTP de l'API BTP Location. Ajoute le jeton JWT quand il est connu.
class ApiClient {
  ApiClient({required this.baseUrl, http.Client? httpClient})
      : _http = httpClient ?? http.Client();

  final String baseUrl;
  final http.Client _http;
  String? token;

  // ---- Auth -------------------------------------------------------------

  Future<({String token, UserProfile user})> login(String identifier, String password) async {
    final json = await _send('POST', '/api/auth/login',
        body: {'identifier': identifier, 'password': password});
    return (token: json['accessToken'] as String, user: UserProfile.fromJson(json['user']));
  }

  Future<({String token, UserProfile user})> register({
    required String accountType,
    String? firstName,
    String? lastName,
    String? companyName,
    required String phone,
    String? email,
    required String password,
    required bool acceptTerms,
  }) async {
    final json = await _send('POST', '/api/auth/register', body: {
      'accountType': accountType,
      'firstName': firstName,
      'lastName': lastName,
      'companyName': companyName,
      'phone': phone,
      'email': (email == null || email.isEmpty) ? null : email,
      'password': password,
      'acceptTerms': acceptTerms,
    });
    return (token: json['accessToken'] as String, user: UserProfile.fromJson(json['user']));
  }

  Future<UserProfile> me() async => UserProfile.fromJson(await _send('GET', '/api/users/me'));

  // ---- Catalogue --------------------------------------------------------

  Future<List<Category>> categories() async {
    final list = await _send('GET', '/api/categories') as List;
    return list.map((e) => Category.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<PageResult<Equipment>> searchEquipments({
    String? query,
    int? categoryId,
    String? region,
    int page = 0,
    int size = 20,
  }) async {
    final params = <String, String>{
      'page': '$page',
      'size': '$size',
      if (query != null && query.isNotEmpty) 'q': query,
      if (categoryId != null) 'categoryId': '$categoryId',
      if (region != null && region.isNotEmpty) 'region': region,
    };
    final json = await _send('GET', '/api/equipments', query: params);
    return PageResult.fromJson(json, Equipment.fromJson);
  }

  // ---- Interne ----------------------------------------------------------

  Future<dynamic> _send(String method, String path,
      {Map<String, dynamic>? body, Map<String, String>? query}) async {
    final uri = Uri.parse('$baseUrl$path').replace(queryParameters: query);
    final request = http.Request(method, uri)
      ..headers['Accept'] = 'application/json';
    if (token != null) request.headers['Authorization'] = 'Bearer $token';
    if (body != null) {
      request.headers['Content-Type'] = 'application/json';
      request.body = jsonEncode(body);
    }

    final http.Response response;
    try {
      response = await http.Response.fromStream(await _http.send(request));
    } catch (_) {
      throw ApiException(0, 'Serveur injoignable. Vérifiez votre connexion.');
    }

    final text = utf8.decode(response.bodyBytes);
    final decoded = text.isEmpty ? null : jsonDecode(text);
    if (response.statusCode >= 200 && response.statusCode < 300) return decoded;

    var message = switch (response.statusCode) {
      401 => 'Identifiants invalides ou session expirée',
      403 => 'Action non autorisée',
      404 => 'Ressource introuvable',
      _ => 'Erreur ${response.statusCode}',
    };
    var fields = <String, String>{};
    if (decoded is Map<String, dynamic>) {
      message = (decoded['detail'] as String?) ?? message;
      final errors = decoded['errors'];
      if (errors is Map) fields = errors.map((k, v) => MapEntry('$k', '$v'));
    }
    throw ApiException(response.statusCode, message, fields);
  }
}
