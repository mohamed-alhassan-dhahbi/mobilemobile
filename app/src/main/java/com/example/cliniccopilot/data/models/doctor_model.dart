class DoctorModel {
  final String id;
  final String name;
  final String specialty;
  final String qualification;
  final String contactNumber;
  final String imageUrl;
  final double rating;
  final int totalReviews;

  DoctorModel({
    required this.id,
    required this.name,
    required this.specialty,
    required this.qualification,
    required this.contactNumber,
    required this.imageUrl,
    required this.rating,
    required this.totalReviews,
  });

  factory DoctorModel.fromJson(Map<String, dynamic> json) => DoctorModel(
        id: json['id'] as String,
        name: json['name'] as String,
        specialty: json['specialty'] as String,
        qualification: json['qualification'] as String,
        contactNumber: json['contactNumber'] as String,
        imageUrl: json['imageUrl'] as String,
        rating: (json['rating'] as num).toDouble(),
        totalReviews: json['totalReviews'] as int,
      );

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'specialty': specialty,
        'qualification': qualification,
        'contactNumber': contactNumber,
        'imageUrl': imageUrl,
        'rating': rating,
        'totalReviews': totalReviews,
      };

  DoctorToEntity toEntity() => DoctorToEntity(
        id: id,
        name: name,
        specialty: specialty,
        qualification: qualification,
        contactNumber: contactNumber,
        imageUrl: imageUrl,
        rating: rating,
        totalReviews: totalReviews,
      );
}

class DoctorToEntity {
  final String id;
  final String name;
  final String specialty;
  final String qualification;
  final String contactNumber;
  final String imageUrl;
  final double rating;
  final int totalReviews;

  DoctorToEntity({
    required this.id,
    required this.name,
    required this.specialty,
    required this.qualification,
    required this.contactNumber,
    required this.imageUrl,
    required this.rating,
    required this.totalReviews,
  });

  Map<String, dynamic> toJson() => {
        'id': id,
        'name': name,
        'specialty': specialty,
        'qualification': qualification,
        'contactNumber': contactNumber,
        'imageUrl': imageUrl,
        'rating': rating,
        'totalReviews': totalReviews,
      };

  factory DoctorToEntity.fromJson(Map<String, dynamic> json) => DoctorToEntity(
        id: json['id'] as String,
        name: json['name'] as String,
        specialty: json['specialty'] as String,
        qualification: json['qualification'] as String,
        contactNumber: json['contactNumber'] as String,
        imageUrl: json['imageUrl'] as String,
        rating: (json['rating'] as num).toDouble(),
        totalReviews: json['totalReviews'] as int,
      );
}