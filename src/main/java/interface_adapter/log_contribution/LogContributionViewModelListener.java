package interface_adapter.log_contribution;

import view.LogContributionView;

/**
 * View Model Listener for Use Case 2: Log a Savings Contribution.
 * Implemented by {@link LogContributionView}.
 */
public interface LogContributionViewModelListener {

  /**
   * Method called when the view state has changed.
   */
  void stateChanged();
}
