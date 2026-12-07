package interface_adapter.log_contribution;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import use_case.log_contribution.LogContributionOutputBoundary;
import use_case.log_contribution.LogContributionOutputData;
import use_case.log_contribution.LogContributionTripOptionOutputData;

/** Presenter for Use Case 2: Log a Savings Contribution. */
public class LogContributionPresenter implements LogContributionOutputBoundary {

  private final LogContributionViewModel logContributionViewModel;

  /**
   * Initializes the {@link LogContributionViewModel}.
   *
   * @param logContributionViewModel the view model
   */
  public LogContributionPresenter(LogContributionViewModel logContributionViewModel) {
    this.logContributionViewModel = logContributionViewModel;
  }

  /**
   * Shows a list of {@link LogContributionTripOptionOutputData} that the user is a part of.
   *
   * @param trips list of trips that user is a part of
   */
  @Override
  public void showTrips(List<LogContributionTripOptionOutputData> trips) {
    final List<LogContributionViewModelTripChoice> choices = new ArrayList<>();
    for (LogContributionTripOptionOutputData trip : trips) {
      choices.add(new LogContributionViewModelTripChoice(
          trip.getId(),
          trip.toString()));
    }
    LogContributionViewModelState logContributionViewModelState
        = logContributionViewModel.getState();
    logContributionViewModelState.setTrips(choices);

    if (trips.isEmpty()) {
      logContributionViewModelState.setStatusMessage(
          "You don't have any trips yet. Create or join a trip first.");

    } else {
      logContributionViewModelState.setStatusMessage("");
    }
    logContributionViewModel.setState(logContributionViewModelState);
    logContributionViewModel.notifyStateChanged();
  }

  /**
   * Prepares the view model when the user selects a trip.
   *
   * @param outputData the {@link LogContributionOutputData} containing
   *                   the updated data from the new contribution
   */
  @Override
  public void prepareTripView(LogContributionOutputData outputData) {
    final LogContributionViewModelState state = logContributionViewModel.getState();
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setHasSavingsGoal(outputData.isHasSavingsGoal());

    NumberFormat formatter = NumberFormat.getNumberInstance();
    formatter.setMinimumFractionDigits(2);
    formatter.setMaximumFractionDigits(2);

    state.setTotalSaved(formatter.format(outputData.getTotalSaved()));
    state.setSavingsGoal(formatter.format(outputData.getSavingsGoal()));

    state.setOnTrack(outputData.isOnTrack());
    state.setUserProgress(outputData.getUserProgress());
    state.setUserGoalReached(outputData.isUserGoalReached());
    state.setWeeksRemaining(Integer.toString(outputData.getWeeksRemaining()));

    if (outputData.isUserGoalReached() || !outputData.isHasSavingsGoal()) {
      state.setWeeklyRequired("");
      state.setWeeklyPace("");
    } else {
      state.setWeeklyRequired(formatter.format(outputData.getWeeklyRequired()));
      state.setWeeklyPace(formatter.format(outputData.getWeeklyPace()));
    }

    state.setGroupSaved(formatter.format(outputData.getGroupSaved()));
    state.setGroupGoal(formatter.format(outputData.getGroupGoal()));
    state.setGroupProgress(outputData.getGroupProgress());
    state.setGroupGoalReached(outputData.isGroupGoalReached());

    state.setStatusMessage("");
    state.setError(false);
    state.setClearForm(false);

    logContributionViewModel.setState(state);
    logContributionViewModel.notifyStateChanged();

  }

  /**
   * Prepares SuccessView for Use Case 2.
   *
   * @param outputData the {@link LogContributionOutputData} containing
   *                   the updated data from the new contribution
   */
  @Override
  public void prepareSuccessView(LogContributionOutputData outputData) {
    final LogContributionViewModelState state = logContributionViewModel.getState();
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setHasSavingsGoal(outputData.isHasSavingsGoal());

    NumberFormat formatter = NumberFormat.getNumberInstance();
    formatter.setMinimumFractionDigits(2);
    formatter.setMaximumFractionDigits(2);

    state.setTotalSaved(formatter.format(outputData.getTotalSaved()));
    state.setSavingsGoal(formatter.format(outputData.getSavingsGoal()));

    state.setOnTrack(outputData.isOnTrack());
    state.setUserProgress(outputData.getUserProgress());
    state.setUserGoalReached(outputData.isUserGoalReached());
    state.setWeeksRemaining(Integer.toString(outputData.getWeeksRemaining()));

    if (outputData.isUserGoalReached()) {
      state.setWeeklyRequired("");
      state.setWeeklyPace("");
    } else {
      state.setWeeklyRequired(formatter.format(outputData.getWeeklyRequired()));
      state.setWeeklyPace(formatter.format(outputData.getWeeklyPace()));
    }

    state.setGroupSaved(formatter.format(outputData.getGroupSaved()));
    state.setGroupGoal(formatter.format(outputData.getGroupGoal()));
    state.setGroupProgress(outputData.getGroupProgress());
    state.setGroupGoalReached(outputData.isGroupGoalReached());
    state.setStatusMessage("Contribution Saved");
    state.setError(false);
    state.setClearForm(true);

    logContributionViewModel.setState(state);
    logContributionViewModel.notifyStateChanged();
    // Reset the flag for future updates
    state.setClearForm(false);

  }

  /**
   * Prepares the fail view of Use Case 2.
   *
   * @param errorMessage a user-facing message explaining why the contribution was not recorded
   */
  @Override
  public void prepareFailView(String errorMessage) {
    final LogContributionViewModelState state = logContributionViewModel.getState();
    state.setStatusMessage(errorMessage);
    state.setError(true);
    state.setClearForm(false);
    logContributionViewModel.setState(state);
    logContributionViewModel.notifyStateChanged();
  }

}
