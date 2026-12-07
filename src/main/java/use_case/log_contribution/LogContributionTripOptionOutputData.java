package use_case.log_contribution;

/** Information needed to select a trip for Use Case 2: Log a Savings Contribution. */
public final class LogContributionTripOptionOutputData {
  private final String id;
  private final String label;

  /**
   * Creates trip options for the trip drop down in Log Contribution View.
   *
   * @param id id of the trip
   * @param label text displayed to user for this trip option
   */
  public LogContributionTripOptionOutputData(String id, String label) {
    this.id = id;
    this.label = label;
  }

  /**
   * Returns the id of the target trip.
   *
   * @return the id of the target trip
   */
  public String getId() {
    return id;
  }

  @Override
  public String toString() {
    return label;
  }
}
