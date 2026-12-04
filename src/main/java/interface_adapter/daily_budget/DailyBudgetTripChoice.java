package interface_adapter.daily_budget;

import java.time.LocalDate;

/** A trip choice formatted for the daily budget screen. */
public final class DailyBudgetTripChoice {
  private final String id;
  private final String label;
  private final LocalDate start;
  private final LocalDate end;

  public DailyBudgetTripChoice(String id, String label, LocalDate start, LocalDate end) {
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
