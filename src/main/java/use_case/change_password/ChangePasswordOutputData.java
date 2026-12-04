package use_case.change_password;

/** Output Data for the Change Password Use Case. */
public class ChangePasswordOutputData {

  private final String username;

  /**
   * Creates a {@link ChangePasswordOutputData}.
   *
   * @param username username of user
   */
  public ChangePasswordOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
