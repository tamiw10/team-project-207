package interface_adapter.logged_in;

/** The view model listener for the logged in use case. */
public interface LoggedInViewModelListener {

  /** The logged-in state was updated. */
  void stateChanged();

  /** A password change attempt occurred. */
  void passwordChanged();
}
