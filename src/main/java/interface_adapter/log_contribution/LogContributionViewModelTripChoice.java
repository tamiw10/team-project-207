package interface_adapter.log_contribution;

/** A trip choice for use case 2: Log a Savings Contribution. */
public class LogContributionViewModelTripChoice {
  private final String id;
  private final String label;

  /**
   * Creates trip choices for the log contribution view.
   *
   * @param id id of the trip
   * @param label text displayed to user for this trip option
   */
  public LogContributionViewModelTripChoice(String id, String label) {
    this.id = id;
    this.label = label;
  }

  public String getId() {
    return id;
  }

  @Override
  public String toString() {
    return label;
  }
}
