class AppointmentsRepository {
  final ClinicApiService _apiService = ClinicApiService();
  final LocalDataSource _localDataSource = LocalDataSource();

  Future<Either<Failure, List<AppointmentModel>>> fetchAppointments() async {
    final result = await _apiService.get('/appointments');

    return result.fold(
      (failure) => Left(failure),
      (json) async {
        final List<dynamic> appointmentList = json['appointments'];
        final appointments =
            appointmentList.map((json) => AppointmentModel.fromJson(json)).toList();

        // Cache appointments
        if (appointments.isNotEmpty) {
          await _localDataSource.setString(
              'last_appointments', jsonEncode(appointmentList));
        }

        return Right(appointments);
      },
    );
  }

  Future<Either<Failure, AppointmentModel>> bookAppointment(
      Map<String, dynamic> appointmentData) async {
    final result = await _apiService.post('/appointments/book', appointmentData);

    return result.fold(
      (failure) => Left(failure),
      (json) => Right(AppointmentModel.fromJson(json)),
    );
  }
}