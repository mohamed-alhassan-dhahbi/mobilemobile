class DoctorsRepositoryImpl implements DoctorsRepository {
  final ClinicApiService _apiService = ClinicApiService();
  final LocalDataSource _localDataSource = LocalDataSource();

  @override
  Future<Either<Failure, List<DoctorEntity>>> fetchDoctors() async {
    final result = await _apiService.get('/doctors');

    return result.fold(
      (failure) => Left(failure),
      (json) async {
        final List<dynamic> doctorList = json['doctors'];
        final doctors =
            doctorList.map((json) => DoctorModel.fromJson(json).toEntity()).toList();

        if (doctors.isNotEmpty) {
          await _localDataSource.setString(
              'last_doctor_list', jsonEncode(doctorList.map((d) => d.toJson()).toList()));
        }

        return Right(doctors);
      },
    );
  }

  @override
  Future<Either<Failure, DoctorEntity>> getDoctorDetails(String doctorId) async {
    final result = await _apiService.get('/doctors/$doctorId');

    return result.fold(
      (failure) => Left(failure),
      (json) => Right(DoctorModel.fromJson(json).toEntity()),
    );
  }
}