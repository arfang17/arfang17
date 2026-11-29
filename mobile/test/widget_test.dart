import 'dart:convert';

import 'package:btp_location/api/api_client.dart';
import 'package:btp_location/auth/auth_controller.dart';
import 'package:btp_location/main.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

class MemoryTokenStore implements TokenStore {
  String? token;
  @override
  Future<String?> read() async => token;
  @override
  Future<void> write(String t) async => token = t;
  @override
  Future<void> clear() async => token = null;
}

http.Response _json(Object body, [int status = 200]) => http.Response.bytes(
      utf8.encode(jsonEncode(body)),
      status,
      headers: {'content-type': 'application/json'},
    );

void main() {
  final fakeApi = MockClient((req) async {
    switch (req.url.path) {
      case '/api/categories':
        return _json([
          {'id': 1, 'name': 'Bétonnières', 'description': null},
        ]);
      case '/api/equipments':
        return _json({
          'content': [
            {
              'id': 10,
              'categoryId': 1,
              'categoryName': 'Bétonnières',
              'name': 'Bétonnière 350 L',
              'brand': 'Altrad',
              'model': 'B350',
              'condition': 'GOOD',
              'knownDefects': null,
              'rentalPrice': 15000,
              'priceUnit': 'DAY',
              'currency': 'XOF',
              'region': 'Dakar',
              'commune': 'Pikine',
            },
          ],
          'page': 0,
          'size': 20,
          'totalElements': 1,
          'totalPages': 1,
        });
      case '/api/auth/login':
        final body = jsonDecode(req.body) as Map<String, dynamic>;
        if (body['password'] != 'motdepasse123') {
          return _json({'detail': 'Identifiants invalides'}, 401);
        }
        return _json({
          'accessToken': 'jwt-token',
          'tokenType': 'Bearer',
          'expiresIn': 86400,
          'user': {
            'id': 1,
            'accountType': 'INDIVIDUAL',
            'firstName': 'Awa',
            'lastName': 'Diop',
            'phone': '+221770000001',
            'role': 'USER',
          },
        });
    }
    return http.Response('', 404);
  });

  testWidgets('affiche les équipements renvoyés par l\'API', (tester) async {
    final auth = AuthController(ApiClient(baseUrl: 'http://api', httpClient: fakeApi), MemoryTokenStore());
    await tester.pumpWidget(BtpLocationApp(auth: auth));
    await tester.pumpAndSettle();

    expect(find.text('Bétonnière 350 L'), findsOneWidget);
    expect(find.text('15000 FCFA / jour'), findsOneWidget);
    expect(find.text('Bétonnières'), findsOneWidget); // filtre catégorie
  });

  test('la connexion stocke le jeton et l\'utilise ensuite', () async {
    final store = MemoryTokenStore();
    final api = ApiClient(baseUrl: 'http://api', httpClient: fakeApi);
    final auth = AuthController(api, store);

    await auth.login('+221770000001', 'motdepasse123');

    expect(auth.isAuthenticated, isTrue);
    expect(auth.user!.displayName, 'Awa Diop');
    expect(store.token, 'jwt-token');
    expect(api.token, 'jwt-token');
  });

  test('un mauvais mot de passe lève une ApiException 401', () async {
    final auth = AuthController(ApiClient(baseUrl: 'http://api', httpClient: fakeApi), MemoryTokenStore());
    expect(
      () => auth.login('+221770000001', 'faux'),
      throwsA(isA<ApiException>().having((e) => e.statusCode, 'statusCode', 401)),
    );
  });
}
