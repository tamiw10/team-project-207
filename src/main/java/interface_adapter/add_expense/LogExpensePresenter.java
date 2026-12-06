package interface_adapter.add_expense;

import interface_adapter.add_expense.AddExpenseState.DayOption;
import interface_adapter.add_expense.AddExpenseState.ExpenseRow;
import interface_adapter.add_expense.AddExpenseState.TripOption;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import use_case.log_expense.LogExpenseItemOutputData;
import use_case.log_expense.LogExpenseOutputBoundary;
import use_case.log_expense.LogExpenseOutputData;
import use_case.log_expense.LogExpenseSelectTripOutputData;
import use_case.log_expense.LogExpenseTripOptionOutputData;

/**
 * Presenter for Use Case 3: Log an expense. Formats {@link LogExpenseOutputData} or error messages
 * into {@link AddExpenseState} and notifies {@link AddExpenseViewModel}.
 */
public class LogExpensePresenter implements LogExpenseOutputBoundary {

  private static final DateTimeFormatter DATE_LABEL =
      DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.CANADA);
  private static final String MONEY_PATTERN = "#,##0.00";

  private final AddExpenseViewModel addExpenseViewModel;

  /**
   * Creates a {@link LogExpensePresenter}.
   *
   * @param addExpenseViewModel the view model updated by this presenter
   */
  public LogExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
    this.addExpenseViewModel = addExpenseViewModel;
  }

  /**
   * Updates {@link AddExpenseViewModel} with the saved expense list, sets a confirmation status,
   * and signals the view to clear the form.
   *
   * @param outputData the updated trip expenses returned by {@link
   *     use_case.log_expense.LogExpenseInteractor}
   */
  @Override
  public void prepareSuccessView(LogExpenseOutputData outputData) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setExpenses(formatExpenses(outputData.getExpenses(), outputData.getHomeCurrency()));
    state.setDayOptions(formatDays(outputData.getExpenses()));
    state.setStatusMessage("Expense saved");
    state.setError(false);
    state.setClearForm(true);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Updates {@link AddExpenseViewModel} to show the newly selected trip, its expenses, and the
   * trips available in the picker. The user's form inputs are kept.
   *
   * @param outputData the selected trip returned by {@link
   *     use_case.log_expense.LogExpenseInteractor}
   */
  @Override
  public void prepareTripSelectedView(LogExpenseSelectTripOutputData outputData) {
    final AddExpenseState state = addExpenseViewModel.getState();
    final List<TripOption> options = new ArrayList<>();
    for (LogExpenseTripOptionOutputData option : outputData.getTripOptions()) {
      options.add(new TripOption(option.getId(), option.getName()));
    }
    // A different user opening the screen must not see what the previous user typed.
    final boolean differentUser = !outputData.getUsername().equals(state.getUsername());
    state.setUsername(outputData.getUsername());
    state.setTripOptions(options);
    state.setCategoryOptions(outputData.getCategories());
    state.setTripId(outputData.getTripId());
    state.setTripName(outputData.getTripName());
    state.setHomeCurrency(outputData.getHomeCurrency());
    state.setExpenses(formatExpenses(outputData.getExpenses(), outputData.getHomeCurrency()));
    state.setDayOptions(formatDays(outputData.getExpenses()));
    state.setStatusMessage("");
    state.setError(false);
    state.setClearForm(differentUser);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Clears the screen for {@code username} and shows why no trip can be displayed, so nothing from
   * a previously shown trip is left on screen.
   *
   * @param username the signed-in user
   * @param errorMessage the reason no trip is shown
   */
  @Override
  public void prepareNoTripView(String username, String errorMessage) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setUsername(username);
    state.setTripOptions(List.of());
    state.setTripId("");
    state.setTripName("");
    state.setExpenses(List.of());
    state.setDayOptions(List.of());
    state.setStatusMessage(errorMessage);
    state.setError(true);
    state.setClearForm(true);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Updates {@link AddExpenseViewModel} with an error message without clearing the user's form
   * inputs.
   *
   * @param errorMessage the failure reason to display
   */
  @Override
  public void prepareFailView(String errorMessage) {
    final AddExpenseState state = addExpenseViewModel.getState();
    state.setStatusMessage(errorMessage);
    state.setError(true);
    state.setClearForm(false);
    addExpenseViewModel.notifyStateChanged();
  }

  /**
   * Converts {@link LogExpenseItemOutputData} values into {@link ExpenseRow} display rows.
   * Foreign-currency expenses include the original amount and currency in parentheses (e.g.,
   * {@code Taxi (9,000 JPY)}).
   *
   * @param expenses the trip's expenses
   * @param homeCurrency the trip's home currency code
   * @return formatted rows ready for display in {@link view.AddExpenseView}
   */
  public static List<ExpenseRow> formatExpenses(
      List<LogExpenseItemOutputData> expenses, String homeCurrency) {
    final DecimalFormat moneyFormat = new DecimalFormat(MONEY_PATTERN);
    final DecimalFormat wholeOrDecimal = new DecimalFormat("#,##0.##");
    final List<ExpenseRow> rows = new ArrayList<>();
    for (LogExpenseItemOutputData expense : expenses) {
      final String desc;
      if (!expense.getCurrency().equalsIgnoreCase(homeCurrency)) {
        desc =
            expense.getDescription()
                + " ("
                + wholeOrDecimal.format(expense.getAmount())
                + " "
                + expense.getCurrency()
                + ")";
      } else {
        desc = expense.getDescription();
      }
      final String homeAmount = "$" + moneyFormat.format(expense.getAmountInHomeCurrency());
      rows.add(
          new ExpenseRow(
              desc,
              expense.getPayerUsername(),
              homeAmount,
              expense.getDate().toString(),
              DATE_LABEL.format(expense.getDate())));
    }
    return rows;
  }

  /**
   * Groups expenses by the day they were paid, keeping the order the days first appear in, and
   * totals each day in the home currency.
   *
   * @param expenses the trip's expenses
   * @return one {@link DayOption} per day that has expenses
   */
  public static List<DayOption> formatDays(List<LogExpenseItemOutputData> expenses) {
    final Map<LocalDate, double[]> totals = new LinkedHashMap<>();
    for (LogExpenseItemOutputData expense : expenses) {
      final double[] dayTotal = totals.computeIfAbsent(expense.getDate(), day -> new double[2]);
      dayTotal[0] += expense.getAmountInHomeCurrency();
      dayTotal[1]++;
    }
    final DecimalFormat moneyFormat = new DecimalFormat(MONEY_PATTERN);
    final List<DayOption> days = new ArrayList<>();
    for (Map.Entry<LocalDate, double[]> entry : totals.entrySet()) {
      days.add(
          new DayOption(
              entry.getKey().toString(),
              DATE_LABEL.format(entry.getKey()),
              (int) entry.getValue()[1],
              "$" + moneyFormat.format(entry.getValue()[0])));
    }
    return days;
  }
}
