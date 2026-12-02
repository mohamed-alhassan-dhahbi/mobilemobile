abstract class AppointmentsRepository {
  Future<Either<Failure, List<AppointmentEntity>>> fetchAppointments();
  Future<Either<Failure, AppointmentEntity>> bookAppointment(
      Map<String, dynamic> appointmentData);
}