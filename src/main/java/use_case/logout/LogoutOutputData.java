package use_case.logout;

/** Output Data for the Logout Use Case. */
public class LogoutOutputData {

  private final String username;

  /**
   * Creates a {@link LogoutOutputData}.
   *
   * @param username username of user
   */
  public LogoutOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
