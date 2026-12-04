package entity;

/** Factory for creating CommonUser objects. */
public class UserFactory {

  /**
   * Creates a user's profile.
   *
   * @param name username of user
   * @param password password of user
   * @return user object
   */
  public User create(String name, String password) {
    return new User(name, password);
  }
}
