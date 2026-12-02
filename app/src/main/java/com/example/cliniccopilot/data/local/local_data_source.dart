import 'package:shared_preferences/shared_preferences.dart';

class LocalDataSource {
  late final SharedPreferences _prefs;

  LocalDataSource() {
    _prefs = SharedPreferences.getInstance().then((prefs) {
      this._prefs = prefs;
    });
  }

  Future<String?> getString(String key) async =>
      _prefs.getString(key);

  Future<String> getStringRequired(String key) async {
    final value = _prefs.getString(key);
    if (value == null) {
      throw FormatException('Key not found: $key');
    }
    return value;
  }

  Future<void> setString(String key, String value) async =>
      _prefs.setString(key, value);

  Future<void> remove(String key) async => _prefs.remove(key);

  Future<void> clear() async => _prefs.clear();

  Future<bool> containsKey(String key) async =>
      _prefs.containsKey(key);
}