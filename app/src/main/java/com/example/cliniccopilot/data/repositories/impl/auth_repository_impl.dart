class AuthRepositoryImpl implements AuthRepository {
  final ClinicApiService _apiService = ClinicApiService();
  final LocalDataSource _localDataSource = LocalDataSource();

  @override
  Future<Either<Failure, AuthEntity>> login(String email, String password) async {
    final result = await _apiService.post('/auth/login', {
      'email': email,
      'password': password,
    });

    return result.fold(
      (failure) => Left(failure),
      (json) async {
        final authModel = AuthModel.fromJson(json);
        await _localDataSource.setString('current_user', jsonEncode(json));
        return Right(authModel.toEntity());
      },
    );
  }

  @override
  Future<Either<Failure, AuthEntity>> getCurrentUser() async {
    final cached = await _localDataSource.getString('current_user');
    if (cached != null) {
      final json = jsonDecode(cached) as Map<String, dynamic>;
      final authModel = AuthModel.fromJson(json);
      return Right(authModel.toEntity());
    }

    return const Left(Failure('No cached user found'));
  }

  @override
  Future<Either<Failure, void>> logout() async {
    await _localDataSource.remove('current_user');
    return const Right(null);
  }
}