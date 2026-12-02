class DoctorEntity {
  final String id;
  final String name;
  final String specialty;
  final String qualification;
  final String contactNumber;
  final String imageUrl;
  final double rating;
  final int totalReviews;

  DoctorEntity({
    required this.id,
    required this.name,
    required this.specialty,
    required this.qualification,
    required this.contactNumber,
    required this.imageUrl,
    required this.rating,
    required this.totalReviews,
  });

  factory DoctorEntity.fromMap(Map<String, dynamic> map) => DoctorEntity(
        id: map['id'] as String,
        name: map['name'] as String,
        specialty: map['specialty'] as String,
        qualification: map['qualification'] as String,
        contactNumber: map['contactNumber'] as String,
        imageUrl: map['imageUrl'] as String,
        rating: (map['rating'] as num).toDouble(),
        totalReviews: map['totalReviews'] as int,
      );

  Map<String, dynamic> toMap() => {
        'id': id,
        'name': name,
        'specialty': specialty,
        'qualification': qualification,
        'contactNumber': contactNumber,
        'imageUrl': imageUrl,
        'rating': rating,
        'totalReviews': totalReviews,
      };

  DoctorEntity copyWith({
    String? id,
    String? name,
    String? specialty,
    String? qualification,
    String? contactNumber,
    String? imageUrl,
    double? rating,
    int? totalReviews,
  }) =>
      DoctorEntity(
        id: id ?? this.id,
        name: name ?? this.name,
        specialty: specialty ?? this.specialty,
        qualification: qualification ?? this.qualification,
        contactNumber: contactNumber ?? this.contactNumber,
        imageUrl: imageUrl ?? this.imageUrl,
        rating: rating ?? this.rating,
        totalReviews: totalReviews ?? this.totalReviews,
      );
}