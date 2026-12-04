package interface_adapter.signup;

import view.SignupView;

/**
 * View model listener for the Signup use case.
 * Implemented by the {@link SignupView}.
 */
public interface SignupViewModelListener {

  /** The signup state was updated. */
  void stateChanged();
}
