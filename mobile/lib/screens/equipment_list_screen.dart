import 'package:material_ui/material_ui.dart';

import '../api/api_client.dart';
import '../api/models.dart';
import '../auth/auth_controller.dart';
import 'login_screen.dart';

/// Accueil : recherche publique des équipements (accessible aux visiteurs).
class EquipmentListScreen extends StatefulWidget {
  const EquipmentListScreen({super.key, required this.auth});

  final AuthController auth;

  @override
  State<EquipmentListScreen> createState() => _EquipmentListScreenState();
}

class _EquipmentListScreenState extends State<EquipmentListScreen> {
  final _search = TextEditingController();
  List<Category> _categories = [];
  int? _categoryId;
  late Future<PageResult<Equipment>> _results;

  ApiClient get _api => widget.auth.api;

  @override
  void initState() {
    super.initState();
    _results = _load();
    _api.categories().then((c) {
      if (mounted) setState(() => _categories = c);
    }).catchError((_) {});
  }

  Future<PageResult<Equipment>> _load() =>
      _api.searchEquipments(query: _search.text.trim(), categoryId: _categoryId);

  void _refresh() => setState(() => _results = _load());

  @override
  void dispose() {
    _search.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final auth = widget.auth;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Matériel BTP'),
        actions: [
          ListenableBuilder(
            listenable: auth,
            builder: (context, _) => auth.isAuthenticated
                ? IconButton(
                    tooltip: 'Se déconnecter (${auth.user!.displayName})',
                    icon: const Icon(Icons.logout),
                    onPressed: auth.logout,
                  )
                : TextButton(
                    onPressed: () => Navigator.of(context).push(
                      MaterialPageRoute(builder: (_) => LoginScreen(auth: auth)),
                    ),
                    child: const Text('Se connecter'),
                  ),
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 4),
            child: TextField(
              controller: _search,
              textInputAction: TextInputAction.search,
              decoration: const InputDecoration(
                hintText: 'Bétonnière, compacteur, marque…',
                prefixIcon: Icon(Icons.search),
                border: OutlineInputBorder(),
              ),
              onSubmitted: (_) => _refresh(),
            ),
          ),
          if (_categories.isNotEmpty)
            SizedBox(
              height: 48,
              child: ListView(
                scrollDirection: Axis.horizontal,
                padding: const EdgeInsets.symmetric(horizontal: 12),
                children: [
                  for (final c in _categories)
                    Padding(
                      padding: const EdgeInsets.symmetric(horizontal: 4),
                      child: FilterChip(
                        label: Text(c.name),
                        selected: _categoryId == c.id,
                        onSelected: (sel) {
                          _categoryId = sel ? c.id : null;
                          _refresh();
                        },
                      ),
                    ),
                ],
              ),
            ),
          Expanded(
            child: RefreshIndicator(
              onRefresh: () async {
                _refresh();
                await _results;
              },
              child: FutureBuilder<PageResult<Equipment>>(
                future: _results,
                builder: (context, snap) {
                  if (snap.connectionState != ConnectionState.done) {
                    return const Center(child: CircularProgressIndicator());
                  }
                  if (snap.hasError) {
                    return _Message(
                      icon: Icons.cloud_off,
                      text: '${snap.error}',
                      action: FilledButton(onPressed: _refresh, child: const Text('Réessayer')),
                    );
                  }
                  final items = snap.data!.content;
                  if (items.isEmpty) {
                    return const _Message(icon: Icons.construction, text: 'Aucun équipement trouvé');
                  }
                  return ListView.separated(
                    itemCount: items.length,
                    separatorBuilder: (_, _) => const Divider(height: 1),
                    itemBuilder: (context, i) => _EquipmentTile(items[i]),
                  );
                },
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _EquipmentTile extends StatelessWidget {
  const _EquipmentTile(this.e);
  final Equipment e;

  @override
  Widget build(BuildContext context) {
    final subtitle = [
      e.categoryName,
      if (e.brand != null) [e.brand, e.model].whereType<String>().join(' '),
      '${e.commune}, ${e.region}',
    ].join(' · ');
    return ListTile(
      leading: const CircleAvatar(child: Icon(Icons.construction)),
      title: Text(e.name),
      subtitle: Text(subtitle),
      trailing: Text(e.priceLabel, style: Theme.of(context).textTheme.labelLarge),
    );
  }
}

class _Message extends StatelessWidget {
  const _Message({required this.icon, required this.text, this.action});
  final IconData icon;
  final String text;
  final Widget? action;

  @override
  Widget build(BuildContext context) {
    // ListView pour que le « tirer pour rafraîchir » reste possible.
    return ListView(
      padding: const EdgeInsets.all(32),
      children: [
        Icon(icon, size: 48),
        const SizedBox(height: 12),
        Text(text, textAlign: TextAlign.center),
        if (action != null) ...[const SizedBox(height: 12), Center(child: action)],
      ],
    );
  }
}
