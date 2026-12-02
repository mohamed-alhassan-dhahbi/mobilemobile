import 'auth_entity.dart';

abstract class AuthUseCase extends UseCase<AuthEntity, LoginParams> {
  factory AuthUseCase() => _instance;
  AuthUseCase._internal factory _instance = _AuthUseCaseImpl();

  Future<Either<Failure, AuthEntity>> login(LoginParams params);
}

class LoginParams {
  final String email;
  final String password;
  LoginParams(this.email, this.password);
}

class _AuthUseCaseImpl implements AuthUseCase {
  @override
  Future<Either<Failure, AuthEntity>> login(LoginParams params) async {
    // Validate input
    if (params.email.isEmpty || params.password.isEmpty) {
      return const Either.left(Failure('Email and password are required'));
    }

    // Simulate authentication
    await Future.delayed(const Duration(seconds: 1));

    // In real app, validate credentials against backend
    if (params.email.contains('@') && params.password.length >= 6) {
      return const Either.right(AuthEntity(
        id: 'user_123',
        email: 'user@example.com',
        name: 'Patient',
        isAuthenticated: true,
      ));
    }

    return const Either.left(Failure('Invalid credentials'));
  }
}