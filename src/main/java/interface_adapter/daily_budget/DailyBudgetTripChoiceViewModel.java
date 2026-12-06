package interface_adapter.daily_budget;

import java.time.LocalDate;

/** A trip choice formatted for the daily budget screen. */
public final class DailyBudgetTripChoiceViewModel {
  private final String id;
  private final String label;
  private final LocalDate start;
  private final LocalDate end;

  /**
   * Creates a trip choice for the daily budget view.
   *
   * @param id the trip ID
   * @param label the text shown in the trip picker
   * @param start the first day of the trip
   * @param end the last day of the trip, inclusive
   */
  public DailyBudgetTripChoiceViewModel(String id, String label, LocalDate start, LocalDate end) {
    this.id = id;
    this.label = label;
    this.start = start;
    this.end = end;
  }

  public String getId() {
    return id;
  }

  public LocalDate getStart() {
    return start;
  }

  public LocalDate getEnd() {
    return end;
  }

  @Override
  public String toString() {
    return label;
  }
}
