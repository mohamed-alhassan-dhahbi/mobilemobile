import 'package:flutter/material.dart';
import 'package:cliniccopilot/core/theme/app_theme.dart';
import 'package:cliniccopilot/domain/entities/doctor_entity.dart';
import 'package:cliniccopilot/data/repositories/doctors_repository_impl.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final _doctorsRepository = DoctorsRepositoryImpl();
  final _scrollController = ScrollController();
  bool _isLoading = true;
  List<DoctorEntity> _doctors = [];
  String? _errorMessage;

  @override
  void initState() {
    super.initState();
    _loadDoctors();
  }

  Future<void> _loadDoctors() async {
    final result = await _doctorsRepository.fetchDoctors();
    setState(() {
      _isLoading = false;
      _errorMessage = null;
      _doctors = result.fold(
        (failure) => [],
        (doctors) => doctors,
      );
    });
  }

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = AppTheme.of(context).colorScheme;

    return Scaffold(
      appBar: AppBar(
        title: Text('Clinic Copilot', style: TextStyle(color: colorScheme.onPrimary)),
        backgroundColor: colorScheme.primary,
        foregroundColor: colorScheme.onPrimary,
        elevation: 0,
      ),
      body: _isLoading
          ? const Center(child: CircularProgressIndicator())
          : _buildDoctorList(colorScheme),
    );
  }

  Widget _buildDoctorList(ColorScheme colorScheme) {
    return RefreshIndicator(
      onRefresh: _loadDoctors,
      child: ListView.builder(
        controller: _scrollController,
        padding: const EdgeInsets.all(16.0),
        itemCount: _doctors.length,
        itemBuilder: (context, index) {
          final doctor = _doctors[index];
          return _DoctorCard(doctor, colorScheme);
        },
      ),
    );
  }
}

class _DoctorCard extends StatelessWidget {
  final DoctorEntity doctor;
  final ColorScheme colorScheme;

  const _DoctorCard(this.doctor, this.colorScheme);

  @override
  Widget build(BuildContext context) {
    final textTheme = Theme.of(context).textTheme;

    return Card(
      margin: const EdgeInsets.only(bottom: 16),
      child: ListTile(
        contentPadding: const EdgeInsets.all(16),
        leading: CircleAvatar(
          backgroundColor: colorScheme.primaryContainer,
          child: Icon(Icons.person, color: colorScheme.onPrimaryContainer),
        ),
        title: Text(
          doctor.name,
          style: textTheme.titleMedium?.copyWith(
            fontWeight: FontWeight.bold,
            color: colorScheme.onSurface,
          ),
        ),
        subtitle: Text(
          '${doctor.specialty} • Rating: ${doctor.rating.toStringAsFixed(1)}',
          style: textTheme.bodySmall?.copyWith(color: colorScheme.onSurfaceVariant),
        ),
        trailing: const Icon(Icons.arrow_forward_ios,
            size: 16, color: Color(0xFF625b71)),
        onTap: () {
          // Navigate to doctor details
        },
      ),
    );
  }
}