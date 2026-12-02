class AuthEntity {
  final String id;
  final String email;
  final String name;
  final bool isAuthenticated;
  final DateTime lastLogin;

  AuthEntity({
    required this.id,
    required this.email,
    required this.name,
    required this.isAuthenticated,
    DateTime? lastLogin,
  }) : lastLogin = lastLogin ?? DateTime.now();

  factory AuthEntity.fromJson(Map<String, dynamic> json) => AuthEntity(
        id: json['id'] as String,
        email: json['email'] as String,
        name: json['name'] as String,
        isAuthenticated: json['isAuthenticated'] as bool,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'email': email,
        'name': name,
        'isAuthenticated': isAuthenticated,
        'lastLogin': lastLogin.toIso8601String(),
      };

  AuthEntity copyWith({
    String? id,
    String? email,
    String? name,
    bool? isAuthenticated,
    DateTime? lastLogin,
  }) =>
      AuthEntity(
        id: id ?? this.id,
        email: email ?? this.email,
        name: name ?? this.name,
        isAuthenticated: isAuthenticated ?? this.isAuthenticated,
        lastLogin: lastLogin ?? this.lastLogin,
      );
}