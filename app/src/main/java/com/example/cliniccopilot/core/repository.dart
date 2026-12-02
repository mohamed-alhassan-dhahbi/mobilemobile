class Repository {
  final _apiService = ClinicApiService();
  final _localDataSource = LocalDataSource();

  Future<Either<Failure, T>> execute<Type, Params>(
    UseCase<Type, Params> useCase,
    Params params,
  ) async {
    // Try local data source first
    final localResult = await _localDataSource.get(params);
    if (localResult.isValid) {
      return Either.right(localResult.data as Type);
    }

    // Fall back to API
    final apiResult = await _apiService.fetch(params);
    if (apiResult.isSuccess) {
      await _localDataSource.save(apiResult.data);
      return Either.right(apiResult.data as Type);
    }

    return Either.left(Failure(apiResult.error ?? 'Unknown error'));
  }
}

class LocalDataSource {
  Map<String, dynamic> _cache = {};

  Future<CacheResult> get(Parameters params) async {
    final key = params.properties['key'] as String?;
    if (key != null && _cache.containsKey(key)) {
      return CacheResult.valid(_cache[key]);
    }
    return CacheResult.invalid();
  }

  Future<void> save(dynamic data) async {
    // Simple caching - in real app use SharedPreferences or SQLite
    _cache['default'] = data;
  }
}

class CacheResult {
  final bool isValid;
  final dynamic data;
  CacheResult(this.isValid, [this.data]);
}

class ClinicApiService {
  Future<ApiResult> fetch(Parameters params) async {
    // Simulate API call
    await Future.delayed(const Duration(seconds: 500));

    // In real app, this would make an HTTP request
    return const ApiResult.success({'status': 'success'});
  }
}

class ApiResult {
  final bool isSuccess;
  final dynamic data;
  final String? error;
  ApiResult._(this.isSuccess, this.data, this.error);
  static ApiResult success(dynamic data) => ApiResult._(true, data, null);
  static ApiResult failure(String error) => ApiResult._(false, null, error);
}