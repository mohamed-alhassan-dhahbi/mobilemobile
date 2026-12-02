class RemoteDataSource {
  final ClinicApiService _apiService = ClinicApiService();

  Future<Either<Failure, T>> fetch<T>(String endpoint) async {
    return await _apiService.get<T>(endpoint);
  }

  Future<Either<Failure, T>> post<T>(
    String endpoint,
    Map<String, dynamic> body,
  ) async {
    return await _apiService.post<T>(endpoint, body);
  }

  Future<Either<Failure, T>> put<T>(
    String endpoint,
    Map<String, dynamic> body,
  ) async {
    return await _apiService.put<T>(endpoint, body);
  }

  Future<Either<Failure, T>> delete<T>(String endpoint) async {
    return await _apiService.delete<T>(endpoint);
  }
}