package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.log_contribution.LogContributionController;
import interface_adapter.log_contribution.LogContributionViewModelState;
import interface_adapter.log_contribution.LogContributionViewModelTripChoice;
import interface_adapter.log_contribution.LogContributionViewModel;
import interface_adapter.log_contribution.LogContributionViewModelListener;
import interface_adapter.logged_in.LoggedInViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSeparator;
import javax.swing.JTextField;

/** View for Use Case 2: Log a Savings Contribution. */
public class LogContributionView extends JPanel implements LogContributionViewModelListener {

  // Setup
  private static final Color SUCCESS_COLOUR = new Color(27, 127, 55);
  private static final Color ERROR_COLOUR = new Color(198, 40, 40);
  private static final Color BLUE = new Color(0, 121, 255);
  private static final int PADDING = 16;
  private static final int GRID_GAP = 10;

  // variables
  private final LogContributionViewModel logContributionViewModel;
  private LogContributionController logContributionController;
  private ViewManagerModel viewManagerModel;

  // text fields
  private final JTextField amountField = new JTextField(10);
  private final JTextField dateField = new JTextField(10);
  private final JTextField myGoalField = new JTextField(10);
  private final JPanel myGoalPanel = labeledField("My goal", myGoalField);

  // button
  private final JButton logContributionButton = new JButton("Log Contribution");
  private final JButton backButton = new JButton("Back");

  // Labels
  private final JLabel headerLabel = new JLabel("Savings");
  private final JLabel statusLabel = new JLabel(" ");
  final JLabel sectionTitle;
  private final JPanel contributionLoggedPanel = new JPanel();
  private final JLabel myGoalDisplayLabel = new JLabel();
  private final JLabel contributionLoggedLabel = new JLabel();
  private final JLabel savingsProgressLabel = new JLabel();
  private final JLabel weeksRemainingLabel = new JLabel();
  private final JLabel weeklyRequiredLabel = new JLabel();
  private final JLabel weeklyPaceLabel = new JLabel();
  private final JLabel onTrackLabel = new JLabel();
  private final JLabel groupProgressLabel = new JLabel();

  // Progress bars
  private final JProgressBar personalProgressBar = new JProgressBar(0, 100);
  private final JProgressBar groupProgressBar = new JProgressBar(0, 100);

  // Dropdown menu of trips
  private final JComboBox<LogContributionViewModelTripChoice> tripDropDown = new JComboBox<>();
  private List<LogContributionViewModelTripChoice> displayedTrips = List.of();
  private boolean updatingPickers;

  /**
   * Creates the {@link LogContributionView} and registers it as a listener on
   * {@code logContributionViewModel}.
   *
   * @param logContributionViewModel the view model observed by this panel.
   */
  public LogContributionView(LogContributionViewModel logContributionViewModel) {

    this.logContributionViewModel = logContributionViewModel;
    this.logContributionViewModel.addListener(this);

    personalProgressBar.setForeground(SUCCESS_COLOUR);
    personalProgressBar.setStringPainted(true);
    personalProgressBar.setPreferredSize(new Dimension(0, 30));
    personalProgressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    personalProgressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
    groupProgressBar.setForeground(BLUE);
    groupProgressBar.setStringPainted(true);
    groupProgressBar.setPreferredSize(new Dimension(0, 30));
    groupProgressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
    groupProgressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

    // Layout
    setLayout(new BorderLayout(0, 12));
    setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

    // Header
    final JPanel topBar = new JPanel(new BorderLayout());
    Theme.heading(headerLabel, 24f);
    topBar.add(headerLabel, BorderLayout.WEST);
    topBar.add(backButton, BorderLayout.EAST);
    add(topBar, BorderLayout.NORTH);

    final JPanel content = new JPanel();
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

    // Section title
    sectionTitle = new JLabel("Log a savings contribution");
    Theme.heading(sectionTitle, 16f);
    sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    content.add(sectionTitle);
    content.add(Box.createVerticalStrut(10));

    // Dropdown trip selection menu
    final JPanel tripSelection = row(labelFor("Select a trip", tripDropDown), tripDropDown);
    tripSelection.setAlignmentX(LEFT_ALIGNMENT);
    content.add(tripSelection);
    content.add(Box.createVerticalStrut(10));

    // Text fields
    final JPanel formGrid = new JPanel(new GridLayout(1, 3, GRID_GAP, GRID_GAP));
    formGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
    formGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

    formGrid.add(labeledField("Amount", amountField));
    formGrid.add(labeledField("Date (YYYY-MM-DD)", dateField));
    formGrid.add(myGoalPanel);
    content.add(formGrid);
    content.add(Box.createVerticalStrut(12));

    // Button
    final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    Theme.accent(logContributionButton);
    actionRow.add(logContributionButton);
    actionRow.add(Box.createHorizontalStrut(5));
    actionRow.add(statusLabel);
    content.add(actionRow);
    content.add(Box.createVerticalStrut(15));

    final JSeparator separator = new JSeparator();
    separator.setAlignmentX(Component.LEFT_ALIGNMENT);
    separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
    content.add(separator);
    content.add(Box.createVerticalStrut(15));

    // Set subtitle fonts
    contributionLoggedLabel.setFont(contributionLoggedLabel.getFont().deriveFont(Font.BOLD, 14f));
    onTrackLabel.setFont(onTrackLabel.getFont().deriveFont(Font.BOLD, 14f));
    contributionLoggedPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

    // Add components
    contributionLoggedPanel.setLayout(new BoxLayout(contributionLoggedPanel, BoxLayout.Y_AXIS));
    contributionLoggedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    contributionLoggedPanel.add(Box.createVerticalStrut(15));
    contributionLoggedPanel.add(contributionLoggedLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(myGoalDisplayLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(savingsProgressLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(personalProgressBar);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(weeksRemainingLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(weeklyRequiredLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(weeklyPaceLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(20));
    contributionLoggedPanel.add(onTrackLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(groupProgressLabel);
    contributionLoggedPanel.add(Box.createVerticalStrut(5));
    contributionLoggedPanel.add(groupProgressBar);
    contributionLoggedPanel.add(Box.createVerticalStrut(15));

    // create separate panel
    contributionLoggedPanel.setOpaque(false);
    final JPanel tripInfo = new RoundedPanel(
        new BorderLayout(0, 16), 22, Theme.CARD, Theme.MIST, 2);
    tripInfo.setLayout(new BoxLayout(tripInfo, BoxLayout.Y_AXIS));
    tripInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
    tripInfo.add(contributionLoggedPanel);

    content.add(tripInfo);

    add(content, BorderLayout.CENTER);

    // Action listeners
    logContributionButton.addActionListener(evt -> {
      final LogContributionViewModelTripChoice trip = selectedTrip();
      if (trip != null && logContributionController != null) {
        logContributionController.execute(
            trip.getId(),
            amountField.getText(),
            dateField.getText(),
            myGoalField.getText());
      }
    });

    tripDropDown.addActionListener(evt -> {
      final LogContributionViewModelTripChoice chosen = selectedTrip();
      if (!updatingPickers && (chosen != null) && (logContributionController != null)) {
        logContributionController.selectTrip(chosen.getId());
      }
    });

    backButton.addActionListener(evt -> {
      if (viewManagerModel != null) {
        viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
      }
    });
    updateView();

  }

  private static JPanel labeledField(String labelText, Component field) {
    final JPanel panel = new JPanel(new BorderLayout(0, 4));
    panel.add(new JLabel(labelText), BorderLayout.NORTH);
    panel.add(field, BorderLayout.CENTER);
    return panel;
  }

  public void setLogContributionController(LogContributionController logContributionController) {
    this.logContributionController = logContributionController;
  }

  public void setViewManagerModel(ViewManagerModel viewManagerModel) {
    this.viewManagerModel = viewManagerModel;
  }

  /**
   * Changes state and calls update view when a user interacts with the log contribution view.
   */
  @Override
  public void stateChanged() {
    final LogContributionViewModelState state = logContributionViewModel.getState();

    updatingPickers = true;

    // Trips displayed is not a trip the user is a member of
    if (!displayedTrips.equals(state.getTrips())) {
      displayedTrips = state.getTrips();
      tripDropDown.setModel(
          new DefaultComboBoxModel<>(
              state.getTrips().toArray(
                      new LogContributionViewModelTripChoice[0]
              )
          )
      );
    }
    for (int i = 0; i < tripDropDown.getItemCount(); i++) {
      if (tripDropDown.getItemAt(i).getId().equals(state.getTripId())) {
        tripDropDown.setSelectedIndex(i);
        break;
      }
    }
    updatingPickers = false;
    selectTrip();
  }

  /**
   * Creates the updated view before and after a user logs a savings contribution.
   */
  public void updateView() {
    final LogContributionViewModelState state = logContributionViewModel.getState();
    final String tripName = state.getTripName();
    headerLabel.setText(
        tripName == null || tripName.isBlank() ? "Savings" : "Savings - " + tripName);

    sectionTitle.setText("Log Savings Contribution (in " + state.getHomeCurrency() + ")");

    myGoalPanel.setVisible(!state.isHasSavingsGoal());
    myGoalDisplayLabel.setVisible(state.isHasSavingsGoal());
    statusLabel.setText(state.getStatusMessage());
    contributionLoggedPanel.setVisible(state.isHasSavingsGoal());

    myGoalDisplayLabel.setText("My goal: "
        + state.getHomeCurrency()
        + " "
        + state.getSavingsGoal());

    contributionLoggedLabel.setForeground(SUCCESS_COLOUR);

    if (state.isUserGoalReached()) {
      contributionLoggedLabel.setText("Goal reached!");
    } else {
      contributionLoggedLabel.setText("Contributions Logged");
    }
    savingsProgressLabel.setText("Saved: "
        + state.getHomeCurrency()
        + " "
        + state.getTotalSaved()
        + " of "
        + state.getHomeCurrency()
        + " "
        + state.getSavingsGoal());

    weeksRemainingLabel.setText("Weeks until the trip starts: " + state.getWeeksRemaining());

    if (!state.isGroupGoalReached()) {
      onTrackLabel.setForeground(state.isOnTrack() ? SUCCESS_COLOUR : ERROR_COLOUR);
      onTrackLabel.setText(state.isOnTrack()
          ? "On track"
          : "Behind: save more each week to reach your goal");
    } else {
      onTrackLabel.setText("");
    }

    groupProgressLabel.setText("Group: "
        + state.getHomeCurrency()
        + " "
        + state.getGroupSaved()
        + " of "
        + state.getHomeCurrency()
        + " "
        + state.getGroupGoal());
    personalProgressBar.setValue((int) (Math.min(state.getUserProgress(), 1.0) * 100));
    groupProgressBar.setValue((int) (Math.min(state.getGroupProgress(), 1.0) * 100));

    // Hide weekly information when the goal is reached
    weeklyRequiredLabel.setVisible(!state.isUserGoalReached());
    weeklyPaceLabel.setVisible(!state.isUserGoalReached());

    if (!state.isUserGoalReached()) {
      weeklyRequiredLabel.setText("You need to save "
          + state.getHomeCurrency()
          + " "
          + state.getWeeklyRequired()
          + " per week from now on");
      weeklyPaceLabel.setText("You have been saving "
          + state.getHomeCurrency()
          + " "
          + state.getWeeklyPace()
          + " per week so far");
    }

    // Clear fields only when requested by the presenter
    if (state.isClearForm()) {
      amountField.setText("");
      dateField.setText("");
      myGoalField.setText("");
    }

    // Show error or success message
    statusLabel.setForeground(
        state.isError() ? ERROR_COLOUR : SUCCESS_COLOUR
    );

    revalidate();
    repaint();
  }

  /**
   * View when user selects a trip.
   */
  private void selectTrip() {
    final LogContributionViewModelTripChoice trip = selectedTrip();
    final boolean hasTrip = trip != null;
    amountField.setEnabled(hasTrip);
    dateField.setEnabled(hasTrip);
    myGoalField.setEnabled(hasTrip);
    logContributionButton.setEnabled(hasTrip);
    tripDropDown.setEnabled(hasTrip);

    if (!hasTrip) {
      statusLabel.setText("You don't have any trips yet. Create or join a trip first");
    }
    updateView();
  }

  private LogContributionViewModelTripChoice selectedTrip() {
    return (LogContributionViewModelTripChoice) tripDropDown.getSelectedItem();
  }

  /**
   * Return a label with text and a component inside.
   *
   * @param text in the label
   * @param component in the label
   * @return label with text and a component inside
   */
  public static JLabel labelFor(String text, Component component) {
    final JLabel label = new JLabel(text);
    label.setLabelFor(component);
    return label;
  }

  private static JPanel row(Component... components) {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING));
    for (Component component : components) {
      panel.add(component);
    }
    return panel;
  }
}
