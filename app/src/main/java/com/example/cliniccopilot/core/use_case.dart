abstract class UseCase<Type, Params> {
  final _repository = Repository();

  Future<Either<Failure, Type>> call(Params params) async {
    return await _repository.execute(this, params);
  }
}

class Parameters<Type> {
  final Map<String, dynamic> properties;
  Parameters(this.properties);
}

class UseCaseException implements Exception {
  final String message;
  UseCaseException(this.message);
}

enum class Either<L, R> {
  left(L),
  right(R);

  final L? left;
  final R? right;

  const Either.left(L left) : left = left, right = null;
  const Either.right(R right) : left = null, right = right;

  L getOrElse(L defaultValue) =>
      this == Either.left ? left : defaultValue;
  R getOrElse2(R defaultValue) =>
      this == Either.right ? right : defaultValue;
}

class Failure {
  final String message;
  Failure(this.message);
}