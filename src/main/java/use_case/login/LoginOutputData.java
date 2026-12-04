package use_case.login;

/** Output Data for the Login Use Case. */
public class LoginOutputData {

  private final String username;

  /**
   * Creates a {@link LoginOutputData} containing the username for the trip.
   *
   * @param username username of the user
   */
  public LoginOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
