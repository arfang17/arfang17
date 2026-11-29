class UserProfile {
  final int id;
  final String accountType;
  final String? firstName;
  final String? lastName;
  final String? companyName;
  final String phone;
  final String? email;
  final String role;

  const UserProfile({
    required this.id,
    required this.accountType,
    required this.phone,
    required this.role,
    this.firstName,
    this.lastName,
    this.companyName,
    this.email,
  });

  String get displayName => accountType == 'COMPANY'
      ? (companyName ?? phone)
      : '${firstName ?? ''} ${lastName ?? ''}'.trim();

  factory UserProfile.fromJson(Map<String, dynamic> j) => UserProfile(
        id: j['id'] as int,
        accountType: j['accountType'] as String,
        firstName: j['firstName'] as String?,
        lastName: j['lastName'] as String?,
        companyName: j['companyName'] as String?,
        phone: j['phone'] as String,
        email: j['email'] as String?,
        role: j['role'] as String,
      );
}

class Category {
  final int id;
  final String name;
  final String? description;

  const Category({required this.id, required this.name, this.description});

  factory Category.fromJson(Map<String, dynamic> j) => Category(
        id: j['id'] as int,
        name: j['name'] as String,
        description: j['description'] as String?,
      );
}

class Equipment {
  final int id;
  final int categoryId;
  final String categoryName;
  final String name;
  final String? brand;
  final String? model;
  final String condition;
  final String? knownDefects;
  final num rentalPrice;
  final String priceUnit;
  final String currency;
  final String region;
  final String commune;

  const Equipment({
    required this.id,
    required this.categoryId,
    required this.categoryName,
    required this.name,
    required this.condition,
    required this.rentalPrice,
    required this.priceUnit,
    required this.currency,
    required this.region,
    required this.commune,
    this.brand,
    this.model,
    this.knownDefects,
  });

  factory Equipment.fromJson(Map<String, dynamic> j) => Equipment(
        id: j['id'] as int,
        categoryId: j['categoryId'] as int,
        categoryName: j['categoryName'] as String,
        name: j['name'] as String,
        brand: j['brand'] as String?,
        model: j['model'] as String?,
        condition: j['condition'] as String,
        knownDefects: j['knownDefects'] as String?,
        rentalPrice: j['rentalPrice'] as num,
        priceUnit: j['priceUnit'] as String,
        currency: j['currency'] as String,
        region: j['region'] as String,
        commune: j['commune'] as String,
      );

  static const _units = {'HOUR': 'heure', 'DAY': 'jour', 'WEEK': 'semaine', 'MONTH': 'mois'};

  String get priceLabel {
    final unit = _units[priceUnit] ?? priceUnit.toLowerCase();
    final cur = currency == 'XOF' ? 'FCFA' : currency;
    return '${rentalPrice.toStringAsFixed(0)} $cur / $unit';
  }
}

class PageResult<T> {
  final List<T> content;
  final int page;
  final int totalPages;
  final int totalElements;

  const PageResult({
    required this.content,
    required this.page,
    required this.totalPages,
    required this.totalElements,
  });

  bool get hasNext => page + 1 < totalPages;

  factory PageResult.fromJson(Map<String, dynamic> j, T Function(Map<String, dynamic>) item) =>
      PageResult(
        content: (j['content'] as List).map((e) => item(e as Map<String, dynamic>)).toList(),
        page: j['page'] as int,
        totalPages: j['totalPages'] as int,
        totalElements: j['totalElements'] as int,
      );
}
