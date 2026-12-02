class AssessmentEntity {
  final String id;
  final String patientName;
  final String doctorName;
  final String type;
  final String status;
  final DateTime dateCreated;
  final Map<String, dynamic> answers;
  final String result;

  AssessmentEntity({
    required this.id,
    required this.patientName,
    required this.doctorName,
    required this.type,
    required this.status,
    required this.dateCreated,
    required this.answers,
    required this.result,
  });

  factory AssessmentEntity.fromMap(Map<String, dynamic> map) => AssessmentEntity(
        id: map['id'] as String,
        patientName: map['patientName'] as String,
        doctorName: map['doctorName'] as String,
        type: map['type'] as String,
        status: map['status'] as String,
        dateCreated: map['dateCreated'] != null
            ? DateTime.parse(map['dateCreated'] as String)
            : DateTime.now(),
        answers: Map<String, dynamic>.from(map['answers'] as Map),
        result: map['result'] as String,
      );

  Map<String, dynamic> toMap() => {
        'id': id,
        'patientName': patientName,
        'doctorName': doctorName,
        'type': type,
        'status': status,
        'dateCreated': dateCreated.toIso8601String(),
        'answers': answers,
        'result': result,
      };

  AssessmentEntity copyWith({
    String? id,
    String? patientName,
    String? doctorName,
    String? type,
    String? status,
    DateTime? dateCreated,
    Map<String, dynamic>? answers,
    String? result,
  }) =>
      AssessmentEntity(
        id: id ?? this.id,
        patientName: patientName ?? this.patientName,
        doctorName: doctorName ?? this.doctorName,
        type: type ?? this.type,
        status: status ?? this.status,
        dateCreated: dateCreated ?? this.dateCreated,
        answers: answers ?? this.answers,
        result: result ?? this.result,
      );
}