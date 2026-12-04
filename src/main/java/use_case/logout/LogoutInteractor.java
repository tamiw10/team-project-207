package use_case.logout;

/** The Logout Interactor. */
public class LogoutInteractor implements LogoutInputBoundary {
  private final LogoutUserDataAccessInterface userDataAccessObject;
  private final LogoutOutputBoundary logoutPresenter;

  /**
   * Creates a {@link LogoutInteractor}.
   *
   * @param userDataAccessInterface data access for user
   * @param logoutOutputBoundary output boundary for presenting success or failure
   */
  public LogoutInteractor(
      LogoutUserDataAccessInterface userDataAccessInterface,
      LogoutOutputBoundary logoutOutputBoundary) {
    this.userDataAccessObject = userDataAccessInterface;
    this.logoutPresenter = logoutOutputBoundary;
  }

  @Override
  public void execute() {
    final String username = userDataAccessObject.getCurrentUsername();
    userDataAccessObject.setCurrentUsername(null);
    logoutPresenter.prepareSuccessView(new LogoutOutputData(username));
  }
}
