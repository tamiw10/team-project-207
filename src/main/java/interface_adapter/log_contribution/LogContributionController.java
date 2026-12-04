package interface_adapter.log_contribution;

import use_case.log_contribution.LogContributionInputBoundary;
import use_case.log_contribution.LogContributionInputData;

/** Controller for Use Case 2: Log a Savings Contribution. */
public class LogContributionController {

  private final LogContributionInputBoundary logContributionUseCaseInteractor;

  /**
   * Creates a {@link LogContributionController}.
   *
   * @param logContributionUseCaseInteractor the input boundary for logging a savings contribution
   */
  public LogContributionController(LogContributionInputBoundary logContributionUseCaseInteractor) {
    this.logContributionUseCaseInteractor = logContributionUseCaseInteractor;
  }

  /**
   * Executes Log Contribution use case.
   *
   * @param tripId the id of the trip the contribution is for
   * @param amountText the amount contributed towards the goal as entered
   * @param dateText the date logged as entered
   * @param savingsGoalText the user's savings goal as entered
   */
  public void execute(String tripId, String amountText, String dateText, String savingsGoalText) {
    final LogContributionInputData inputData =
        new LogContributionInputData(tripId, amountText, dateText, savingsGoalText);

    logContributionUseCaseInteractor.execute(inputData);
  }

  /**
   * Opens the Log Contribution use case.
   */
  public void open() {
    logContributionUseCaseInteractor.open();
  }

  /**
   * Selects the trip the user selects from the dropdown menu.
   *
   * @param tripId the id of the trip the contribution is for
   */
  public void selectTrip(String tripId) {
    logContributionUseCaseInteractor.selectTrip(tripId);
  }
}
