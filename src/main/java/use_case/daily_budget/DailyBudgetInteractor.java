package use_case.daily_budget;

import entity.Contribution;
import entity.Expense;
import entity.ExpenseCategory;
import entity.Trip;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Views a member's trip-day budget and lets them change their personal daily budget. */
public final class DailyBudgetInteractor implements DailyBudgetInputBoundary {
  private final DailyBudgetDataAccessInterface trips;
  private final Supplier<String> currentUsername;
  private final DailyBudgetOutputBoundary presenter;

  /**
   * Creates the daily budget interactor.
   *
   * @param trips the trip and expense data access boundary
   * @param currentUsername supplies the signed-in username or {@code null}
   * @param presenter the output boundary for results and errors
   */
  public DailyBudgetInteractor(
      DailyBudgetDataAccessInterface trips,
      Supplier<String> currentUsername,
      DailyBudgetOutputBoundary presenter) {
    this.trips = trips;
    this.currentUsername = currentUsername;
    this.presenter = presenter;
  }

  /** Loads the member's trips and prioritizes their current trip. */
  @Override
  public void open() {
    final String username = currentUsername.get();
    final List<DailyBudgetTripOptionOutputData> options = new ArrayList<>();
    if (username != null) {
      final String currentTripId = trips.getCurrentTripId();
      for (Trip trip : trips.getTripsForMember(username)) {
        final DailyBudgetTripOptionOutputData option =
            new DailyBudgetTripOptionOutputData(
                trip.getId(),
                trip.getName() + " — " + trip.getDestination(),
                trip.getStartDate(),
                trip.getEndDate());
        if (trip.getId().equals(currentTripId)) {
          options.add(0, option);
        } else {
          options.add(option);
        }
      }
    }
    presenter.showTrips(options);
  }

  /**
   * Calculates and presents the budget for a valid trip day.
   *
   * @param input the selected trip and date
   */
  @Override
  public void execute(DailyBudgetInputData input) {
    final Trip trip = validateDay(input);
    if (trip != null) {
      trips.setCurrentTripId(trip.getId());
      presenter.showSummary(summarize(trip, input.getDate()), false);
    }
  }

  /**
   * Saves a valid budget before presenting a recalculated summary.
   *
   * @param input the selected day and the proposed daily budget
   */
  @Override
  public void changeBudget(ChangeBudgetInputData input) {
    final Trip trip = validateDay(input.getDay());
    if (trip == null) {
      return;
    }

    final double budget;
    try {
      final String rawAmount = input.getAmount();
      final BigDecimal amount = new BigDecimal(rawAmount == null ? "" : rawAmount.strip());
      budget = amount.setScale(2, RoundingMode.HALF_UP).doubleValue();
      if (amount.signum() < 0 || !Double.isFinite(budget)) {
        throw new NumberFormatException();
      }
    } catch (NumberFormatException exception) {
      presenter.showError("Daily budget must be a number (0 or more).");
      return;
    }

    final String username = currentUsername.get();
    if (!trips.updateDailyBudget(trip, username, input.getDay().getDate(), budget)) {
      presenter.showError("Could not save the daily budget. Please try again.");
      return;
    }
    presenter.showSummary(summarize(trip, input.getDay().getDate()), true);
  }

  /** Returns the authorized trip, or reports an error and returns {@code null}. */
  private Trip validateDay(DailyBudgetInputData input) {
    final String username = currentUsername.get();
    final Trip trip = trips.getTrip(input.getTripId());
    if (username == null || trip == null || !trip.hasMember(username)) {
      presenter.showError("Choose a trip you belong to.");
      return null;
    }
    if (!trip.containsDate(input.getDate())) {
      presenter.showError("Choose a date within the trip.");
      return null;
    }
    return trip;
  }

  /** Divides shared trip expenses among members, then calculates the selected member's totals. */
  private DailyBudgetOutputData summarize(Trip trip, LocalDate date) {
    final String username = currentUsername.get();
    final BigDecimal budget =
        BigDecimal.valueOf(trip.getDailyBudget(username, date)).setScale(2, RoundingMode.HALF_UP);
    BigDecimal contributions = BigDecimal.ZERO;
    for (Contribution contribution : trips.getContributions(trip.getId())) {
      contributions = contributions.add(BigDecimal.valueOf(contribution.getAmount()));
    }
    final BigDecimal averageContribution =
        contributions.divide(
            BigDecimal.valueOf(trip.getMemberUsernames().size()), 2, RoundingMode.HALF_UP);
    final Map<ExpenseCategory, BigDecimal> categoryAmounts =
        new EnumMap<>(ExpenseCategory.class);
    BigDecimal spentBefore = BigDecimal.ZERO;
    BigDecimal spentToday = BigDecimal.ZERO;
    BigDecimal budgetBefore = BigDecimal.ZERO;
    BigDecimal totalBudget = BigDecimal.ZERO;
    for (LocalDate tripDate : trip.getDates()) {
      final BigDecimal dateBudget =
          BigDecimal.valueOf(trip.getDailyBudget(username, tripDate))
              .setScale(2, RoundingMode.HALF_UP);
      totalBudget = totalBudget.add(dateBudget);
      if (tripDate.isBefore(date)) {
        budgetBefore = budgetBefore.add(dateBudget);
      }
    }
    final BigDecimal memberCount = BigDecimal.valueOf(trip.getMemberUsernames().size());

    for (Expense expense : trips.getExpenses(trip.getId())) {
      final LocalDate expenseDate = expense.getDate();
      final BigDecimal amount =
          BigDecimal.valueOf(expense.getAmountInHomeCurrency())
              .divide(memberCount, 2, RoundingMode.HALF_UP);
      if (expenseDate.equals(date)) {
        spentToday = spentToday.add(amount);
        categoryAmounts.merge(expense.getCategory(), amount, BigDecimal::add);
      } else if (expenseDate.isBefore(date) && trip.containsDate(expenseDate)) {
        spentBefore = spentBefore.add(amount);
      }
    }

    final BigDecimal tripDays =
        BigDecimal.valueOf(ChronoUnit.DAYS.between(trip.getStartDate(), trip.getEndDate()) + 1);
    final BigDecimal carryOver = budgetBefore.subtract(spentBefore);
    final BigDecimal projectedCost =
        spentBefore
            .add(spentToday)
            .multiply(tripDays)
            .divide(
                BigDecimal.valueOf(ChronoUnit.DAYS.between(trip.getStartDate(), date) + 1),
                MathContext.DECIMAL128);

    final Map<String, BigDecimal> categories = new LinkedHashMap<>();
    for (Map.Entry<ExpenseCategory, BigDecimal> entry : categoryAmounts.entrySet()) {
      categories.put(entry.getKey().name(), entry.getValue());
    }

    return new DailyBudgetOutputData(
        date,
        trip.getHomeCurrency(),
        budget,
        averageContribution,
        carryOver,
        spentToday,
        categories,
        projectedCost,
        totalBudget);
  }
}
