import 'package:material_ui/material_ui.dart';

import 'api/api_client.dart';
import 'auth/auth_controller.dart';
import 'config.dart';
import 'screens/equipment_list_screen.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final auth = AuthController(ApiClient(baseUrl: apiBaseUrl), SecureTokenStore());
  await auth.restore();
  runApp(BtpLocationApp(auth: auth));
}

class BtpLocationApp extends StatelessWidget {
  const BtpLocationApp({super.key, required this.auth});

  final AuthController auth;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'BTP Location',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFFF2A900)),
        inputDecorationTheme: const InputDecorationTheme(isDense: true),
      ),
      home: EquipmentListScreen(auth: auth),
    );
  }
}
