class DoctorsRepository {
  final ClinicApiService _apiService = ClinicApiService();
  final LocalDataSource _localDataSource = LocalDataSource();

  Future<Either<Failure, List<DoctorModel>>> fetchDoctors() async {
    final result = await _apiService.get('/doctors');

    return result.fold(
      (failure) => Left(failure),
      (json) async {
        final List<dynamic> doctorList = json['doctors'];
        final doctors = doctorList.map((json) => DoctorModel.fromJson(json)).toList();

        // Cache the first doctor list
        if (doctors.isNotEmpty) {
          final firstDoctorJson = doctorList.first;
          await _localDataSource.setString(
              'last_doctor_list', jsonEncode(doctorList));
        }

        return Right(doctors);
      },
    );
  }

  Future<Either<Failure, DoctorModel>> getDoctorDetails(String doctorId) async {
    final result = await _apiService.get('/doctors/$doctorId');

    return result.fold(
      (failure) => Left(failure),
      (json) => Right(DoctorModel.fromJson(json)),
    );
  }
}