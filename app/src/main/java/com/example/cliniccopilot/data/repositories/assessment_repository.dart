class AssessmentRepository {
  final ClinicApiService _apiService = ClinicApiService();
  final LocalDataSource _localDataSource = LocalDataSource();

  Future<Either<Failure, List<AssessmentModel>>> fetchAssessments() async {
    final result = await _apiService.get('/assessments');

    return result.fold(
      (failure) => Left(failure),
      (json) async {
        final List<dynamic> assessmentList = json['assessments'];
        final assessments =
            assessmentList.map((json) => AssessmentModel.fromJson(json)).toList();

        if (assessments.isNotEmpty) {
          await _localDataSource.setString(
              'last_assessments', jsonEncode(assessmentList));
        }

        return Right(assessments);
      },
    );
  }

  Future<Either<Failure, AssessmentModel>> submitAssessment(
      Map<String, dynamic> assessmentData) async {
    final result = await _apiService.post('/assessments/submit', assessmentData);

    return result.fold(
      (failure) => Left(failure),
      (json) => Right(AssessmentModel.fromJson(json)),
    );
  }
}