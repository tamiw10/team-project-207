package interface_adapter.add_expense;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** View state held by {@link AddExpenseViewModel} and rendered by {@link view.AddExpenseView}. */
public class AddExpenseState {

  /** Formatted display row representing a single expense in the expenses list. */
  public static class ExpenseRow {
    private final String description;
    private final String payer;
    private final String amountInHomeCurrency;
    private final String dayKey;
    private final String dateLabel;

    /**
     * Creates a table row for an expense.
     *
     * @param description formatted description, including original foreign amount if applicable
     * @param payer username of the member who paid
     * @param amountInHomeCurrency formatted amount in the trip's home currency
     * @param dayKey the expense date as {@code YYYY-MM-DD}, used to filter by day
     * @param dateLabel the expense date formatted for display, such as "Sat, Jun 6, 2026"
     */
    public ExpenseRow(
        String description,
        String payer,
        String amountInHomeCurrency,
        String dayKey,
        String dateLabel) {
      this.description = description;
      this.payer = payer;
      this.amountInHomeCurrency = amountInHomeCurrency;
      this.dayKey = dayKey;
      this.dateLabel = dateLabel;
    }

    /**
     * Returns the expense date as {@code YYYY-MM-DD}.
     *
     * @return the day key matching a {@link DayOption}
     */
    public String getDayKey() {
      return dayKey;
    }

    /**
     * Returns the expense date formatted for display.
     *
     * @return the date label
     */
    public String getDateLabel() {
      return dateLabel;
    }

    /**
     * Returns the formatted description text.
     *
     * @return the description column value
     */
    public String getDescription() {
      return description;
    }

    /**
     * Returns the payer's username.
     *
     * @return the paid-by column value
     */
    public String getPayer() {
      return payer;
    }

    /**
     * Returns the formatted home-currency amount.
     *
     * @return the home-currency column value
     */
    public String getAmountInHomeCurrency() {
      return amountInHomeCurrency;
    }
  }

  /**
   * A day shown in the day filter, with how much was spent that day. {@link #toString()} returns
   * the label displayed.
   */
  public static class DayOption {
    private final String key;
    private final String label;
    private final int expenseCount;
    private final String total;

    /**
     * Creates a day filter entry.
     *
     * @param key the day as {@code YYYY-MM-DD}
     * @param label the day formatted for display
     * @param expenseCount how many expenses were logged on that day
     * @param total formatted home-currency total spent that day
     */
    public DayOption(String key, String label, int expenseCount, String total) {
      this.key = key;
      this.label = label;
      this.expenseCount = expenseCount;
      this.total = total;
    }

    /**
     * Returns the day as {@code YYYY-MM-DD}.
     *
     * @return the day key
     */
    public String getKey() {
      return key;
    }

    /**
     * Returns how many expenses were logged on that day.
     *
     * @return the expense count
     */
    public int getExpenseCount() {
      return expenseCount;
    }

    /**
     * Returns the formatted home-currency total spent that day.
     *
     * @return the day total, such as "$123.45"
     */
    public String getTotal() {
      return total;
    }

    /**
     * Returns the label shown in the day filter.
     *
     * @return the formatted day
     */
    @Override
    public String toString() {
      return label;
    }
  }

  /** A trip shown in the trip picker. {@link #toString()} returns the label displayed. */
  public static class TripOption {
    private final String id;
    private final String name;

    /**
     * Creates a trip picker entry.
     *
     * @param id the trip id
     * @param name the trip name shown to the user
     */
    public TripOption(String id, String name) {
      this.id = id;
      this.name = name;
    }

    /**
     * Returns the trip id.
     *
     * @return the trip id
     */
    public String getId() {
      return id;
    }

    /**
     * Returns the label shown in the trip picker.
     *
     * @return the trip name
     */
    @Override
    public String toString() {
      return name;
    }
  }

  private String username = "";
  private List<TripOption> tripOptions = new ArrayList<>();
  private List<String> categoryOptions = new ArrayList<>();
  private String tripId = "";
  private String tripName = "";
  private String homeCurrency = "CAD";
  private List<ExpenseRow> expenses = new ArrayList<>();
  private List<DayOption> dayOptions = new ArrayList<>();
  private String statusMessage = "";
  private boolean error = false;
  private boolean clearForm = false;

  /**
   * Returns the signed-in user whose trips can be chosen.
   *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets the signed-in user whose trips can be chosen.
   *
   * @param username the username
   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * Returns the trips the user can switch between.
   *
   * @return an unmodifiable list of {@link TripOption} items
   */
  public List<TripOption> getTripOptions() {
    return Collections.unmodifiableList(tripOptions);
  }

  /**
   * Replaces the trips the user can switch between.
   *
   * @param tripOptions the trip options
   */
  public void setTripOptions(List<TripOption> tripOptions) {
    this.tripOptions = new ArrayList<>(tripOptions);
  }

  /**
   * Returns the category names offered in the category picker.
   *
   * @return an unmodifiable list of category display names
   */
  public List<String> getCategoryOptions() {
    return Collections.unmodifiableList(categoryOptions);
  }

  /**
   * Replaces the category names offered in the category picker.
   *
   * @param categoryOptions the category display names
   */
  public void setCategoryOptions(List<String> categoryOptions) {
    this.categoryOptions = new ArrayList<>(categoryOptions);
  }

  /**
   * Returns the id of the active trip.
   *
   * @return the trip id
   */
  public String getTripId() {
    return tripId;
  }

  /**
   * Sets the id of the active trip.
   *
   * @param tripId the trip id
   */
  public void setTripId(String tripId) {
    this.tripId = tripId;
  }

  /**
   * Returns the display name of the active trip.
   *
   * @return the trip name
   */
  public String getTripName() {
    return tripName;
  }

  /**
   * Sets the display name of the active trip.
   *
   * @param tripName the trip name
   */
  public void setTripName(String tripName) {
    this.tripName = tripName;
  }

  /**
   * Returns the trip's home currency code.
   *
   * @return the ISO 4217 currency code
   */
  public String getHomeCurrency() {
    return homeCurrency;
  }

  /**
   * Sets the trip's home currency code.
   *
   * @param homeCurrency the ISO 4217 currency code
   */
  public void setHomeCurrency(String homeCurrency) {
    this.homeCurrency = homeCurrency;
  }

  /**
   * Returns the formatted expense rows to display in the table.
   *
   * @return an unmodifiable list of {@link ExpenseRow} items
   */
  public List<ExpenseRow> getExpenses() {
    return Collections.unmodifiableList(expenses);
  }

  /**
   * Replaces the formatted expense rows to display in the table.
   *
   * @param expenses the formatted {@link ExpenseRow} list
   */
  public void setExpenses(List<ExpenseRow> expenses) {
    this.expenses = new ArrayList<>(expenses);
  }

  /**
   * Returns the days that have expenses, newest first, for the day filter.
   *
   * @return an unmodifiable list of {@link DayOption} items
   */
  public List<DayOption> getDayOptions() {
    return Collections.unmodifiableList(dayOptions);
  }

  /**
   * Replaces the days offered in the day filter.
   *
   * @param dayOptions the day options
   */
  public void setDayOptions(List<DayOption> dayOptions) {
    this.dayOptions = new ArrayList<>(dayOptions);
  }

  /**
   * Returns the current success or error message shown beside the Save button.
   *
   * @return the status message
   */
  public String getStatusMessage() {
    return statusMessage;
  }

  /**
   * Sets the status message shown beside the Save button.
   *
   * @param statusMessage the status or error text
   */
  public void setStatusMessage(String statusMessage) {
    this.statusMessage = statusMessage;
  }

  /**
   * Returns whether {@link #getStatusMessage()} represents an error.
   *
   * @return {@code true} if the status is an error, {@code false} otherwise
   */
  public boolean isError() {
    return error;
  }

  /**
   * Sets whether the current status message represents an error.
   *
   * @param error {@code true} for an error message, {@code false} for success
   */
  public void setError(boolean error) {
    this.error = error;
  }

  /**
   * Returns whether the view should clear the input fields after this update.
   *
   * @return {@code true} to clear the form fields
   */
  public boolean isClearForm() {
    return clearForm;
  }

  /**
   * Sets whether the view should clear the input fields after this update.
   *
   * @param clearForm {@code true} to clear the form fields
   */
  public void setClearForm(boolean clearForm) {
    this.clearForm = clearForm;
  }
}
