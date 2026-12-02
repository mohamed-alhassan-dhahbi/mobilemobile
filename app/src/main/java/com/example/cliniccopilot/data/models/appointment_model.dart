class AppointmentModel {
  final String id;
  final String patientName;
  final String doctorName;
  final DateTime dateTime;
  final String status;
  final String type;
  final String notes;

  AppointmentModel({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.dateTime,
    required this.status,
    required this.type,
    required this.notes,
  });

  factory AppointmentModel.fromJson(Map<String, dynamic> json) => AppointmentModel(
        id: json['id'] as String,
        patientName: json['patientName'] as String,
        doctorName: json['doctorName'] as String,
        dateTime: DateTime.parse(json['dateTime'] as String),
        status: json['status'] as String,
        type: json['type'] as String,
        notes: json['notes'] as String,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'dateTime': dateTime.toIso8601String(),
        'status': status,
        'type': type,
        'notes': notes,
      };

  AppointmentToEntity toEntity() => AppointmentToEntity(
        id: id,
        patientName: patientName,
        doctorName: doctorName,
        dateTime: dateTime,
        status: status,
        type: type,
        notes: notes,
      );
}

class AppointmentToEntity {
  final String id;
  final String patientName;
  final String doctorName;
  final DateTime dateTime;
  final String status;
  final String type;
  final String notes;

  AppointmentToEntity({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.dateTime,
    required this.status,
    required this.type,
    required this.notes,
  });

  Map<String, dynamic> toJson() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'dateTime': dateTime.toIso8601String(),
        'status': status,
        'type': type,
        'notes': notes,
      };

  factory AppointmentToEntity.fromJson(Map<String, dynamic> json) => AppointmentToEntity(
        id: json['id'] as String,
        patientName: json['patientName'] as String,
        doctorName: json['doctorName'] as String,
        dateTime: DateTime.parse(json['dateTime'] as String),
        status: json['status'] as String,
        type: json['type'] as String,
        notes: json['notes'] as String,
      );
}