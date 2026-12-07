package use_case.log_contribution;

import entity.Contribution;
import entity.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LogContributionInteractorTest {
  private FakeUserDataAccessObject userDataAccessObject;
  private FakeTripDataAccessObject tripDataAccessObject;
  private FakePresenter presenter;
  private LogContributionInteractor interactor;
  private Trip trip;

  @BeforeEach
  void setUp() {

    // Create a trip that starts on February 15, 2027
    trip = new Trip(
            "trip1",
            "Japan Trip",
            "Japan",
            LocalDate.of(2027, 2, 15),
            LocalDate.of(2027, 2, 25),
            "CAD",
            100.0,
            "alice"
    );

    tripDataAccessObject = new FakeTripDataAccessObject(trip);
    userDataAccessObject = new FakeUserDataAccessObject(trip);
    presenter = new FakePresenter();

    interactor = new LogContributionInteractor(
            userDataAccessObject,
            tripDataAccessObject,
            presenter
    );
  }

  // Fake DAOs
  private static class FakeUserDataAccessObject
          implements LogContributionUserDataAccessInterface {

      private final Trip trip;

      FakeUserDataAccessObject(Trip trip) {
          this.trip = trip;
      }

      private String currentUsername = "alice";

      @Override
      public String getCurrentUsername() {
          return currentUsername;
      }
  }

  private static class FakeTripDataAccessObject implements LogContributionTripDataAccessInterface {

    private final Trip trip;
    private final List<Contribution> contributions =
            new ArrayList<>();
    private List<Trip> trips = new ArrayList<>();
    private String currentTripId = "";

    FakeTripDataAccessObject(Trip trip) {
        this.trip = trip;
        this.trips.add(0, trip);
    }

    @Override
    public Trip getTrip(String tripId) {
      if (trip.getId().equals(tripId)) {
        return trip;
      }
      return null;
    }

    @Override
    public String getCurrentTripId() {
        return currentTripId;
    }

    @Override
    public List<Trip> getTripsForMember(String username) {
      final List memberTrips = new ArrayList<>();
        for (Trip trip : trips) {
          if (trip.hasMember(username)) {
            memberTrips.add(0, trip);
          }
        }
        return memberTrips;
    }

    public void setCurrentTripId(String currentTripId) {
      this.currentTripId = currentTripId;
    }

    @Override
    public void saveContribution(Contribution contribution) {
        contributions.add(contribution);
    }

    @Override
    public List<Contribution> getContributions(String tripId) {
        return new ArrayList<>(contributions);
    }

    @Override
    public List<Contribution> getContributions(String tripID, String username) {
      return new ArrayList<>(contributions);
    }
  }

  // Fake Presenter
  private static class FakePresenter implements LogContributionOutputBoundary {

    private LogContributionOutputData outputData;
    private String errorMessage;
    private List<LogContributionTripOptionOutputData> trips;

    @Override
    public void showTrips(List<LogContributionTripOptionOutputData> trips) {
      this.trips = trips;
    }

    @Override
    public void prepareTripView(LogContributionOutputData outputData) {
        this.outputData = outputData;
    }

    @Override
    public void prepareSuccessView(
        LogContributionOutputData outputData) {
      this.outputData = outputData;
    }

    @Override
    public void prepareFailView(String error) {

      this.errorMessage = error;
    }
  }

  // execute() tests
  @Test
  void successFirstContribution() {

    LogContributionInputData inputData =
            new LogContributionInputData(
                    "trip1",
                    "400.0",
                    "2026-11-16",
                    "2000.0"
            );

    interactor.execute(inputData);

    // Check that the contribution was saved
    assertEquals(1, tripDataAccessObject.contributions.size());

    // Check that the contribution has the correct amount
    assertEquals(
            400.0,
            tripDataAccessObject.contributions.get(0).getAmount()
    );

    // Check that the savings goal was recorded
    assertTrue(trip.hasSavingsGoal("alice"));
    assertEquals(2000.0, trip.getSavingsGoal("alice"));

    // Check some calculated output values
    assertEquals(400.0, presenter.outputData.getTotalSaved());
    assertEquals(2000.0, presenter.outputData.getSavingsGoal());
    assertFalse(presenter.outputData.isUserGoalReached());

    // Check that the Interactor produced a success response
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);
  }

  @Test
  void successUserGoalReached() {
    LogContributionInputData inputData1 =
        new LogContributionInputData(
            "trip1",
            "400.0",
            "2026-11-16",
            "2000.0"
        );
    interactor.execute(inputData1);

    LogContributionInputData inputData2 =
        new LogContributionInputData(
            "trip1",
            "1600.0",
            "2026-11-16",
            ""
        );
    interactor.execute(inputData2);

    // Check output values
    assertTrue(presenter.outputData.isUserGoalReached());

    // Check that the Interactor produced a success response
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);

  }

  @Test
  void successExistingSavingsGoal() {
    LogContributionInputData inputData1 =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData1);

    LogContributionInputData inputData2 =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "");

    interactor.execute(inputData2);

    assertEquals(2, tripDataAccessObject.contributions.size());
    assertTrue(trip.hasSavingsGoal("alice"));
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);

  }

  @Test
  void successGoalNotReached() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);
    assertFalse(presenter.outputData.isUserGoalReached());
    assertTrue(trip.hasSavingsGoal("alice"));
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);

  }

  @Test
  void successOnTrack() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "1800.25",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);
    assertTrue(presenter.outputData.isOnTrack());
    assertTrue(trip.hasSavingsGoal("alice"));
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);
  }

  @Test
  void successNotOnTrack() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "1.25",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);
    assertFalse(presenter.outputData.isOnTrack());
    assertTrue(trip.hasSavingsGoal("alice"));
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);
  }

  @Test
  void successGroupGoalReached() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);
    // case when group goal is not reached and contribution is saved
    assertFalse(presenter.outputData.isGroupGoalReached());
    assertTrue(trip.hasSavingsGoal("alice"));
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);
  }

  @Test
  void failureNotAMember() {
    userDataAccessObject.currentUsername = "bob";
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "2000");

    interactor.execute(inputData);

    assertEquals("You are not a member of this trip", presenter.errorMessage);
    assertFalse(trip.hasSavingsGoal("bob"));
    assertNull(presenter.outputData);
  }

  @Test
  void failureNullMember() {
    userDataAccessObject.currentUsername = null;
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "2000");

    interactor.execute(inputData);

    assertEquals("You are not a member of this trip", presenter.errorMessage);
    assertFalse(trip.hasSavingsGoal(null));
    assertNull(presenter.outputData);
  }

  @Test
  void failureMissingGoal() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            "");

    interactor.execute(inputData);

    // check that the contribution was not saved
    assertEquals(0, tripDataAccessObject.contributions.size());

    // check that the savings goal was not recorded
    assertFalse(trip.hasSavingsGoal("alice"));

    // check that the interactor produced a fail response
    assertNull(presenter.outputData);
    assertEquals("Enter a savings goal first", presenter.errorMessage);
  }

  @Test
  void failureNullGoal() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2026-11-17",
            null);

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Enter a savings goal first", presenter.errorMessage);
  }

  @Test
  void failureMissingAmount() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Enter an amount first", presenter.errorMessage);
  }

  @Test
  void failureNullAmount() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            null,
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Enter an amount first", presenter.errorMessage);
  }

  @Test
  void failureMissingDate() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450",
            "",
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Enter a date first", presenter.errorMessage);
  }

  @Test
  void failureNullDate() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450",
            null,
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Enter a date first", presenter.errorMessage);
  }

  @Test
  void failureMissingTrip() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "",
            "450.0",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("No trip is currently open", presenter.errorMessage);
  }

  @Test
  void failureNullTrip() {
    tripDataAccessObject.setCurrentTripId(null);
    LogContributionInputData inputData =
        new LogContributionInputData(
            null,
            "450.0",
            "2026-11-17",
            "2000.0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("No trip is currently open", presenter.errorMessage);
  }

  @Test
  void failureNonNumericSavingsGoal() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450",
            "2026-11-17",
            "abc");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Savings goal must be a number", presenter.errorMessage);
  }

  @Test
  void failureZeroSavingsGoal() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450",
            "2026-11-17",
            "0");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Savings goal must be greater than 0", presenter.errorMessage);
  }

  @Test
  void failureInfiniteSavingsGoal() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450",
            "2026-11-17",
            "Infinity");

    interactor.execute(inputData);

    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Savings goal must be greater than 0", presenter.errorMessage);
  }

  @Test
  void failureZeroAmount() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "0",
            "2026-11-17",
            "2000.0");
    interactor.execute(inputData);
    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Amount must be greater than 0", presenter.errorMessage);
  }

  @Test
  void failureInifiniteAmount() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "Infinity",
            "2026-11-17",
            "2000.0");
    interactor.execute(inputData);
    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
  }

  @Test
  void failureNonNumericAmount() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "abc",
            "2026-11-17",
            "2000.0");
    interactor.execute(inputData);
    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Amount must be a number", presenter.errorMessage);
  }

  @Test
  void failureInvalidDateFormat() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.0",
            "2026-1-17",
            "2000.0");
    interactor.execute(inputData);
    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Date must be in YYYY-MM-DD format", presenter.errorMessage);
  }

  @Test
  void failureDateAfterStart() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.0",
            "2027-02-17",
            "2000.0");
    interactor.execute(inputData);
    assertEquals(0, tripDataAccessObject.contributions.size());
    assertFalse(trip.hasSavingsGoal("alice"));
    assertNull(presenter.outputData);
    assertEquals("Savings are for before the trip starts", presenter.errorMessage);
  }

  @Test
  void failureDateIsStartDate() {
    LogContributionInputData inputData =
        new LogContributionInputData(
            "trip1",
            "450.25",
            "2027-02-15",
            "2500");

    interactor.execute(inputData);

    // check that the contribution was not saved
    assertEquals(0, tripDataAccessObject.contributions.size());

    // check that the savings goal was not recorded
    assertFalse(trip.hasSavingsGoal("alice"));

    // check that the interactor produced a fail response
    assertNull(presenter.outputData);
    assertEquals("Savings are for before the trip starts", presenter.errorMessage);
  }

  // Open Tests
  @Test
  void failureOpenNotLoggedIn() {
    userDataAccessObject.currentUsername = null;
    interactor.open();
    assertEquals("Please log in first", presenter.errorMessage);
  }

  @Test
  void failureOpenNoTrips() {
    tripDataAccessObject.trips = new ArrayList<>();
    interactor.open();
    assertNotNull(presenter.errorMessage);
  }

  @Test
  void successShowsTrips() {
    tripDataAccessObject.trips = new ArrayList<>();
    tripDataAccessObject.trips.add(trip);
    interactor.open();
    assertNotNull(presenter.trips);
    assertEquals(1, presenter.trips.size());
  }

  @Test
  void successOpenCurrentTripFirst() {
    Trip firstTrip = trip;
    Trip secondTrip = new Trip(
        "trip2",
        "Helsinki Trip",
        "Helsinki",
        LocalDate.of(2028, 2, 15),
        LocalDate.of(2028, 2, 25),
        "CAD",
        100.0,
        "alice");

    tripDataAccessObject.trips.add(secondTrip);
    tripDataAccessObject.currentTripId = "trip2";

    interactor.open();
    assertEquals(2, presenter.trips.size());
    assertEquals(secondTrip.getId(), presenter.trips.get(0).getId());
  }

  // selectTrip() Tests
  @Test
  void failureSelectTripNotFound() {
    interactor.selectTrip("trip2");
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.outputData);
  }

  @Test
  void failureSelectTripNotLoggedIn() {
    userDataAccessObject.currentUsername = null;
    interactor.selectTrip("trip1");
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.outputData);
  }

  @Test
  void failureSelectTripNotMember() {
    userDataAccessObject.currentUsername = "bob";
    interactor.selectTrip("trip1");
    assertNotNull(presenter.errorMessage);
    assertNull(presenter.outputData);
  }

  @Test
  void successSelectTrip() {
    interactor.selectTrip("trip1");
    assertNotNull(presenter.outputData);
    assertNull(presenter.errorMessage);
  }

  // buildOutputData tests
  @Test
  void successSelectTripWithNoContributions() {
    trip.setSavingsGoal("alice", 2000);
    interactor.selectTrip("trip1");

    assertNotNull(presenter.outputData);
    assertFalse(presenter.outputData.isOnTrack());
  }

}
