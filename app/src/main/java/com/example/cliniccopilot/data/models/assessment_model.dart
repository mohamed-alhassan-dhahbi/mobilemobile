class AssessmentModel {
  final String id;
  final String patientName;
  final String doctorName;
  final String type;
  final String status;
  final DateTime dateCreated;
  final Map<String, dynamic> answers;
  final String result;

  AssessmentModel({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.type,
    required this.status,
    required this.dateCreated,
    required this.answers,
    required this.result,
  });

  factory AssessmentModel.fromJson(Map<String, dynamic> json) => AssessmentModel(
        id: json['id'] as String,
        patientName: json['patientName'] as String,
        doctorName: json['doctorName'] as String,
        type: json['type'] as String,
        status: json['status'] as String,
        dateCreated: json['dateCreated'] != null
            ? DateTime.parse(json['dateCreated'] as String)
            : DateTime.now(),
        answers: json['answers'] as Map<String, dynamic>,
        result: json['result'] as String,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'type': type,
        'status': status,
        'dateCreated': dateCreated.toIso8601String(),
        'answers': answers,
        'result': result,
      };

  AssessmentToEntity toEntity() => AssessmentToEntity(
        id: id,
        patientName: patientName,
        doctorName: doctorName,
        type: type,
        status: status,
        dateCreated: dateCreated,
        answers: answers,
        result: result,
      );
}

class AssessmentToEntity {
  final String id;
  final String patientName;
  final String doctorName;
  final String type;
  final String status;
  final DateTime dateCreated;
  final Map<String, dynamic> answers;
  final String result;

  AssessmentToEntity({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.type,
    required this.status,
    required this.dateCreated,
    required this.answers,
    required this.result,
  });

  Map<String, dynamic> toJson() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'type': type,
        'status': status,
        'dateCreated': dateCreated.toIso8601String(),
        'answers': answers,
        'result': result,
      };

  factory AssessmentToEntity.fromJson(Map<String, dynamic> json) => AssessmentToEntity(
        id: json['id'] as String,
        patientName: json['patientName'] as String,
        doctorName: json['doctorName'] as String,
        type: json['type'] as String,
        status: json['status'] as String,
        dateCreated: json['dateCreated'] != null
            ? DateTime.parse(json['dateCreated'] as String)
            : DateTime.now(),
        answers: json['answers'] as Map<String, dynamic>,
        result: json['result'] as String,
      );
}