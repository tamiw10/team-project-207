package use_case.login;

/** The Input Data for the Login Use Case. */
public class LoginInputData {

  private final String username;
  private final String password;

  /**
   * Creates a {@link LoginInputData}.
   *
   * @param username username of user
   * @param password password of user
   */
  public LoginInputData(String username, String password) {
    this.username = username;
    this.password = password;
  }

  String getUsername() {
    return username;
  }

  String getPassword() {
    return password;
  }
}
