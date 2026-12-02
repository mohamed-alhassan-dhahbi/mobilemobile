class AppointmentEntity {
  final String id;
  final String patientName;
  final String doctorName;
  final DateTime dateTime;
  final String status;
  final String type;
  final String notes;

  AppointmentEntity({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.dateTime,
    required this.status,
    required this.type,
    required this.notes,
  });

  factory AppointmentEntity.fromMap(Map<String, dynamic> map) => AppointmentEntity(
        id: map['id'] as String,
        patientName: map['patientName'] as String,
        doctorName: map['doctorName'] as String,
        dateTime: map['dateTime'] != null
            ? DateTime.parse(map['dateTime'] as String)
            : DateTime.now(),
        status: map['status'] as String,
        type: map['type'] as String,
        notes: map['notes'] as String,
      );

  Map<String, dynamic> toMap() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'dateTime': dateTime.toIso8601String(),
        'status': status,
        'type': type,
        'notes': notes,
      };

  AppointmentEntity copyWith({
    String? id,
    String? patientName,
    String? doctorName,
    DateTime? dateTime,
    String? status,
    String? type,
    String? notes,
  }) =>
      AppointmentEntity(
        id: id ?? this.id,
        patientName: patientName ?? this.patientName,
        doctorName: doctorName ?? this.doctorName,
        dateTime: dateTime ?? this.dateTime,
        status: status ?? this.status,
        type: type ?? this.type,
        notes: notes ?? this.notes,
      );
}