/// Holds the API key for the lifetime of the app process only: it is never written to disk,
/// so it has to be entered again in Settings after the app was killed.
class Session {
  static String apiKey = '';
}
