import 'package:material_ui/material_ui.dart';

import '../api/api_client.dart';
import '../auth/auth_controller.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key, required this.auth});
  final AuthController auth;

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _form = GlobalKey<FormState>();
  final _firstName = TextEditingController();
  final _lastName = TextEditingController();
  final _company = TextEditingController();
  final _phone = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  String _accountType = 'INDIVIDUAL';
  bool _acceptTerms = false;
  bool _busy = false;
  String? _error;
  Map<String, String> _fieldErrors = {};

  bool get _isCompany => _accountType == 'COMPANY';

  String? _required(String? v) => (v == null || v.trim().isEmpty) ? 'Champ requis' : null;

  Future<void> _submit() async {
    if (!_form.currentState!.validate()) return;
    if (!_acceptTerms) {
      setState(() => _error = "Veuillez accepter les conditions d'utilisation");
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
      _fieldErrors = {};
    });
    try {
      await widget.auth.register(
        accountType: _accountType,
        firstName: _isCompany ? null : _firstName.text.trim(),
        lastName: _isCompany ? null : _lastName.text.trim(),
        companyName: _isCompany ? _company.text.trim() : null,
        phone: _phone.text.trim(),
        email: _email.text.trim(),
        password: _password.text,
        acceptTerms: _acceptTerms,
      );
      if (mounted) Navigator.of(context).pop();
    } on ApiException catch (e) {
      setState(() {
        _error = e.message;
        _fieldErrors = e.fieldErrors;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    for (final c in [_firstName, _lastName, _company, _phone, _email, _password]) {
      c.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Créer un compte')),
      body: Form(
        key: _form,
        child: ListView(
          padding: const EdgeInsets.all(24),
          children: [
            SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: 'INDIVIDUAL', label: Text('Particulier')),
                ButtonSegment(value: 'COMPANY', label: Text('Entreprise')),
              ],
              selected: {_accountType},
              onSelectionChanged: (s) => setState(() => _accountType = s.first),
            ),
            const SizedBox(height: 16),
            if (_isCompany)
              TextFormField(
                controller: _company,
                decoration: const InputDecoration(labelText: 'Raison sociale'),
                validator: _required,
              )
            else ...[
              TextFormField(
                controller: _firstName,
                decoration: const InputDecoration(labelText: 'Prénom'),
                validator: _required,
              ),
              TextFormField(
                controller: _lastName,
                decoration: const InputDecoration(labelText: 'Nom'),
                validator: _required,
              ),
            ],
            TextFormField(
              controller: _phone,
              keyboardType: TextInputType.phone,
              decoration: InputDecoration(
                labelText: 'Téléphone',
                hintText: '+221 77 000 00 00',
                errorText: _fieldErrors['phone'],
              ),
              validator: _required,
            ),
            TextFormField(
              controller: _email,
              keyboardType: TextInputType.emailAddress,
              decoration: InputDecoration(
                labelText: 'E-mail (facultatif)',
                errorText: _fieldErrors['email'],
              ),
            ),
            TextFormField(
              controller: _password,
              obscureText: true,
              decoration: InputDecoration(
                labelText: 'Mot de passe (8 caractères min.)',
                errorText: _fieldErrors['password'],
              ),
              validator: (v) => (v == null || v.length < 8) ? '8 caractères minimum' : null,
            ),
            CheckboxListTile(
              contentPadding: EdgeInsets.zero,
              value: _acceptTerms,
              onChanged: (v) => setState(() => _acceptTerms = v ?? false),
              title: const Text("J'accepte les conditions d'utilisation"),
            ),
            if (_error != null)
              Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
            const SizedBox(height: 16),
            FilledButton(
              onPressed: _busy ? null : _submit,
              child: _busy
                  ? const SizedBox.square(dimension: 20, child: CircularProgressIndicator(strokeWidth: 2))
                  : const Text("S'inscrire"),
            ),
          ],
        ),
      ),
    );
  }
}
