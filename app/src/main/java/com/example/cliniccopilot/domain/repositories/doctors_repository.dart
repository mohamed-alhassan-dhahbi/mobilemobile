abstract class DoctorsRepository {
  Future<Either<Failure, List<DoctorEntity>>> fetchDoctors();
  Future<Either<Failure, DoctorEntity>> getDoctorDetails(String doctorId);
}