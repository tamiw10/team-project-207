package interface_adapter.log_contribution;

import java.util.ArrayList;
import java.util.List;

/** View Model for Use Case 2: Log a Savings Contribution. */
public class LogContributionViewModel {

  public static String VIEW_NAME = "log a contribution";

  private final List<LogContributionViewModelListener> listeners = new ArrayList<>();
  private LogContributionState state = new LogContributionState();

  public LogContributionState getState() {
    return state;
  }

  public void setState(LogContributionState state) {
    this.state = state;
  }

  /**
   * Adds a listener to the list of view model listeners.
   *
   *  @param listener the action listener being added
   */
  public void addListener(LogContributionViewModelListener listener) {
    listeners.add(listener);
  }

  /**
   * Notifies the listener that the view model state has changed.
   */
  public void notifyStateChanged() {
    for (LogContributionViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
