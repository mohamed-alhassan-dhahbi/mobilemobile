class ClinicApiService {
  final _baseUrl = 'https://api.cliniccopilot.com/v1';

  Future<Map<String, dynamic>> _handleResponse(http.Response response) async {
    if (response.statusCode >= 200 && response.statusCode < 300) {
      return jsonDecode(response.body);
    } else {
      throw Exception('API Error: ${response.statusCode} - ${response.body}');
    }
  }

  Future<Either<Failure, T>> get<T>(String endpoint) async {
    try {
      final client = http.Client();
      final uri = Uri.parse('$_baseUrl$endpoint');
      final response = await client.get(uri).timeout(const Duration(seconds: 30));
      final json = await _handleResponse(response);
      return Right(json as T);
    } on http.ClientException {
      return Left(Failure('No internet connection'));
    } on Exception catch (e) {
      return Left(Failure(e.toString()));
    } finally {
      client.close();
    }
  }

  Future<Either<Failure, T>> post<T>(
    String endpoint,
    Map<String, dynamic> body,
  ) async {
    try {
      final client = http.Client();
      final uri = Uri.parse('$_baseUrl$endpoint');
      final response = await client
          .post(uri,
              headers: {'Content-Type': 'application/json'},
              body: jsonEncode(body))
          .timeout(const Duration(seconds: 30));
      final json = await _handleResponse(response);
      return Right(json as T);
    } on http.ClientException {
      return Left(Failure('No internet connection'));
    } on Exception catch (e) {
      return Left(Failure(e.toString()));
    } finally {
      client.close();
    }
  }

  Future<Either<Failure, T>> put<T>(
    String endpoint,
    Map<String, dynamic> body,
  ) async {
    try {
      final client = http.Client();
      final uri = Uri.parse('$_baseUrl$endpoint');
      final response = await client
          .put(uri,
              headers: {'Content-Type': 'application/json'},
              body: jsonEncode(body))
          .timeout(const Duration(seconds: 30));
      final json = await _handleResponse(response);
      return Right(json as T);
    } on http.ClientException {
      return Left(Failure('No internet connection'));
    } on Exception catch (e) {
      return Left(Failure(e.toString()));
    } finally {
      client.close();
    }
  }

  Future<Either<Failure, T>> delete<T>(String endpoint) async {
    try {
      final client = http.Client();
      final uri = Uri.parse('$_baseUrl$endpoint');
      final response = await client.delete(uri).timeout(const Duration(seconds: 30));
      final json = await _handleResponse(response);
      return Right(json as T);
    } on http.ClientException {
      return Left(Failure('No internet connection'));
    } on Exception catch (e) {
      return Left(Failure(e.toString()));
    } finally {
      client.close();
    }
  }
}

class Failure {
  final String message;
  Failure(this.message);
}

Either<Failure, T> Right<T>(T value) => throw UnimplementedError();
Either<Failure, T> Left<T>(Failure error) => throw UnimplementedError();