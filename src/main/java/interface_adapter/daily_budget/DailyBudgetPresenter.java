package interface_adapter.daily_budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import use_case.daily_budget.DailyBudgetOutputBoundary;
import use_case.daily_budget.DailyBudgetOutputData;
import use_case.daily_budget.DailyBudgetTripOptionOutputData;

/** Updates the budget screen after a request succeeds or fails. */
public final class DailyBudgetPresenter implements DailyBudgetOutputBoundary {
  private final DailyBudgetViewModel model;

  /**
   * Creates a presenter for the budget screen.
   *
   * @param model the view model to update
   */
  public DailyBudgetPresenter(DailyBudgetViewModel model) {
    this.model = model;
  }

  /**
   * Resets the screen state with the available trip choices.
   *
   * @param trips the member's available trips
   */
  @Override
  public void showTrips(List<DailyBudgetTripOptionOutputData> trips) {
    final List<DailyBudgetTripChoiceViewModel> choices = new ArrayList<>();
    for (DailyBudgetTripOptionOutputData trip : trips) {
      choices.add(
          new DailyBudgetTripChoiceViewModel(trip.getId(), trip.toString(), trip.getStart(), trip.getEnd()));
    }
    show(new DailyBudgetState(choices, null, "", false));
  }

  /**
   * Publishes a summary and confirms a saved update when applicable.
   *
   * @param summary the calculated budget figures
   * @param budgetUpdated whether a new daily budget was saved
   */
  @Override
  public void showSummary(DailyBudgetOutputData summary, boolean budgetUpdated) {
    final String message = budgetUpdated ? "Daily budget updated." : "";
    show(new DailyBudgetState(model.getState().getTrips(), format(summary), message, false));
  }

  /**
   * Displays an error while preserving the last valid summary.
   *
   * @param message the explanation to display
   */
  @Override
  public void showError(String message) {
    final DailyBudgetState previous = model.getState();
    show(new DailyBudgetState(previous.getTrips(), previous.getSummary(), message, true));
  }

  /** Replaces the view state and notifies its listeners. */
  private void show(DailyBudgetState state) {
    model.setState(state);
    model.notifyStateChanged();
  }

  private static DailyBudgetState.BudgetSummary format(DailyBudgetOutputData data) {
    final String currency = data.getCurrency();
    final List<String> categories = new ArrayList<>();
    for (Map.Entry<String, BigDecimal> entry : data.getCategoryTotals().entrySet()) {
      categories.add(categoryName(entry.getKey()) + ": " + money(entry.getValue(), currency));
    }
    return new DailyBudgetState.BudgetSummary(
        data.getDate().toString(),
        data.getDailyBudget().stripTrailingZeros().toPlainString(),
        money(data.getAverageContributionPerMember(), currency),
        money(data.getAllowance(), currency),
        money(data.getCarryOver(), currency),
        money(data.getSpent(), currency),
        money(data.getRemaining(), currency),
        money(data.getDayOverage(), currency),
        money(data.getProjectedCost(), currency),
        money(data.getTotalBudget(), currency),
        money(data.getProjectedOverage(), currency),
        categories,
        progress(data.getSpent(), data.getAllowance()),
        progress(data.getProjectedCost(), data.getTotalBudget()),
        data.getDayOverage().signum() > 0,
        data.getProjectedOverage().signum() > 0);
  }

  private static int progress(BigDecimal amount, BigDecimal total) {
    if (total.signum() <= 0) {
      return amount.signum() > 0 ? 100 : 0;
    }
    return amount
        .multiply(BigDecimal.valueOf(100))
        .divide(total, 0, RoundingMode.HALF_UP)
        .max(BigDecimal.ZERO)
        .min(BigDecimal.valueOf(100))
        .intValue();
  }

  private static String categoryName(String categoryCode) {
    switch (categoryCode) {
      case "FLIGHT":
        return "Flight";
      case "TRANSPORT":
        return "Transport";
      case "FOOD":
        return "Food";
      case "LODGING":
        return "Lodging";
      case "ACTIVITY":
        return "Activity";
      case "SHOPPING":
        return "Shopping";
      case "OTHER":
        return "Other";
      default:
        return categoryCode;
    }
  }

  private static String money(BigDecimal amount, String currency) {
    return amount.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
  }
}
