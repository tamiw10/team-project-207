package interface_adapter.log_contribution;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import use_case.log_contribution.LogContributionOutputData;
import use_case.log_contribution.LogContributionTripOptionOutputData;

public class LogContributionPresenterTest {
  private LogContributionViewModel logContributionViewModel;
  private LogContributionPresenter logContributionPresenter;

  @BeforeEach
  void setUp() {
    logContributionViewModel = new LogContributionViewModel();
    logContributionPresenter = new LogContributionPresenter(logContributionViewModel);
  }

  @Test
  void successShowTrips() {
    List<LogContributionTripOptionOutputData> trips = new ArrayList<>();
    trips.add(new LogContributionTripOptionOutputData("trip1", "Japan Trip - Japan"));
    logContributionPresenter.showTrips(trips);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals(1, state.getTrips().size());
    assertEquals("trip1", state.getTrips().get(0).getId());
  }

  @Test
  void successShowTripsIsEmpty() {
    logContributionPresenter.showTrips(new ArrayList<>());
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertTrue(state.getTrips().isEmpty());
    assertEquals("You don't have any trips yet. Create or join a trip first.", state.getStatusMessage());
  }

  @Test
  void successPrepareTripView() {
    LogContributionOutputData outputData = new LogContributionOutputData(
        "trip1",
        "Japan Trip",
        "CAD",
        true,
        100.0,
        5.0,
        1,
        95.0,
        5.0,
        false,
        5.0,
        100.0,
        false,
        false,
        5.0,
        5.0);

    logContributionPresenter.prepareTripView(outputData);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals("trip1", state.getTripId());
    assertEquals("Japan Trip", state.getTripName());
    assertEquals("CAD", state.getHomeCurrency());
    assertFalse(state.isError());
    assertEquals("", state.getStatusMessage());
  }

  @Test
  void successPrepareTripUserGoalReached() {
    LogContributionOutputData outputData = new LogContributionOutputData(
        "trip1",
        "Japan Trip",
        "CAD",
        true,
        100.0,
        100.0,
        1,
        0.0,
        100.0,
        true,
        100.0,
        100.0,
        true,
        true,
        100,
        100);

    logContributionPresenter.prepareTripView(outputData);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals("", state.getWeeklyRequired());
    assertEquals("", state.getWeeklyPace());
  }

  @Test
  void successPrepareTripNoSavingsGoal() {
    LogContributionOutputData outputData = new LogContributionOutputData(
        "trip1",
        "Japan Trip",
        "CAD",
        false,
        0,
        0,
        1,
        0.0,
        100.0,
        false,
        0,
        0,
        false,
        false,
        0,
        0);

    logContributionPresenter.prepareTripView(outputData);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertFalse(outputData.isHasSavingsGoal());
    assertEquals("", state.getWeeklyRequired());
    assertEquals("", state.getWeeklyPace());
  }

  @Test
  void successPrepareSuccessView() {
    LogContributionOutputData outputData = new LogContributionOutputData(
        "trip1",
        "Japan Trip",
        "CAD",
        true,
        100.0,
        5.0,
        1,
        95.0,
        5.0,
        false,
        5.0,
        100.0,
        false,
        false,
        5.0,
        5.0);

    logContributionPresenter.prepareSuccessView(outputData);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals("trip1", state.getTripId());
    assertEquals("Japan Trip", state.getTripName());
    assertEquals("CAD", state.getHomeCurrency());
    assertEquals("Contribution Saved", state.getStatusMessage());
    assertFalse(state.isError());
    assertFalse(state.isClearForm());
  }

  @Test
  void successPrepareSuccessUserGoalReached() {
    LogContributionOutputData outputData = new LogContributionOutputData(
        "trip1",
        "Japan Trip",
        "CAD",
        true,
        100.0,
        100.0,
        1,
        0.0,
        100.0,
        true,
        100.0,
        100.0,
        true,
        true,
        100,
        100);

    logContributionPresenter.prepareSuccessView(outputData);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals("", state.getWeeklyRequired());
    assertEquals("", state.getWeeklyPace());
  }

  @Test
  void successPrepareFailView() {
    String errorMessage = "Invalid contribution amount";

    logContributionPresenter.prepareFailView(errorMessage);
    LogContributionViewModelState state = logContributionViewModel.getState();

    assertEquals(errorMessage, state.getStatusMessage());
    assertTrue(state.isError());
    assertFalse(state.isClearForm());
  }
}
