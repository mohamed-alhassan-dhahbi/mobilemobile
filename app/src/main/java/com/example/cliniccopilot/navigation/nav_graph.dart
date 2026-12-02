class AppNavGraph {
  static const String initial = '/auth';
  static const String auth = '/auth';
  static const String home = '/home';
  static const String doctors = '/doctors';
  static const String appointments = '/appointments';
  static const String assessment = '/assessment';
  static const String chat = '/chat';
  static const String reminders = '/reminders';

  static Map<String, String> get routes => {
        initial: '/auth',
        auth: '/auth',
        home: '/home',
        doctors: '/doctors',
        appointments: '/appointments',
        assessment: '/assessment',
        chat: '/chat',
        reminders: '/reminders',
      };
}