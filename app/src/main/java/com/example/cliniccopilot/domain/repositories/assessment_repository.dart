abstract class AssessmentRepository {
  Future<Either<Failure, List<AssessmentEntity>>> fetchAssessments();
  Future<Either<Failure, AssessmentEntity>> submitAssessment(
      Map<String, dynamic> assessmentData);
}