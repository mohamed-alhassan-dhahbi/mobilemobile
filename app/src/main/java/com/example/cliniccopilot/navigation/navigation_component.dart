class NavigationComponent {
  final _navController = NavigatorKey<RootNavigator>();

  Route<dynamic> buildRoute(RouteSettings settings) {
    final name = settings.name;

    return switch (name) {
      AppNavGraph.initial => _buildAuthRoute(settings),
      AppNavGraph.auth => _buildAuthRoute(settings),
      AppNavGraph.home => _buildHomeRoute(settings),
      AppNavGraph.doctors => _buildDoctorsRoute(settings),
      AppNavGraph.appointments => _buildAppointmentsRoute(settings),
      AppNavGraph.assessment => _buildAssessmentRoute(settings),
      AppNavGraph.chat => _buildChatRoute(settings),
      AppNavGraph.reminders => _buildRemindersRoute(settings),
      _ => _buildErrorRoute(settings),
    };
  }

  Page _buildAuthRoute(RouteSettings settings) {
    if (settings.name == AppNavGraph.auth) {
      return const MaterialPage(child: LoginScreen());
    }
    return const MaterialPage(child: RegisterScreen());
  }

  Page _buildHomeRoute(RouteSettings settings) {
    return const MaterialPage(child: HomeScreen());
  }

  Page _buildDoctorsRoute(RouteSettings settings) {
    return const MaterialPage(child: DoctorsListScreen());
  }

  Page _buildAppointmentsRoute(RouteSettings settings) {
    return const MaterialPage(child: AppointmentsScreen());
  }

  Page _buildAssessmentRoute(RouteSettings settings) {
    return const MaterialPage(child: AssessmentScreen());
  }

  Page _buildChatRoute(RouteSettings settings) {
    return const MaterialPage(child: ChatScreen());
  }

  Page _buildRemindersRoute(RouteSettings settings) {
    return const MaterialPage(child: RemindersScreen());
  }

  Page _buildErrorRoute(RouteSettings settings) {
    return const MaterialPage(child: Scaffold(
      body: Center(child: Text('Page not found')),
    ));
  }
}

class NavigatorKey<T extends NavigatorState> GlobalKey<NavigatorState> {
  final GlobalKey state;
  NavigatorKey(this.state);
}