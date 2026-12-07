package interface_adapter.log_contribution;

import org.junit.jupiter.api.BeforeEach;
import use_case.log_contribution.LogContributionInputBoundary;
import use_case.log_contribution.LogContributionInputData;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.AssertionsKt.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogContributionControllerTest {

  public static class FakeLogContributionInputBoundary
      implements LogContributionInputBoundary {

    private LogContributionInputData inputData;
    private boolean openCalled;
    private String selectedTripID;

    @Override
    public void execute(LogContributionInputData inputData) {
      this.inputData = inputData;
    }

    @Override
    public void open() {
      openCalled = true;
    }

    @Override
    public void selectTrip(String tripID) {
      selectedTripID = tripID;
    }
  }

  private FakeLogContributionInputBoundary fakeInteractor;
  private LogContributionController controller;

  @BeforeEach
  void setUp() {
    fakeInteractor = new FakeLogContributionInputBoundary();
    controller = new LogContributionController(fakeInteractor);
  }

  @Test
  void successExecute() {
    controller.execute(
        "trip1",
        "450",
        "2026-11-17",
        "2000.0");

    assertNotNull(fakeInteractor.inputData);
    assertEquals("trip1", fakeInteractor.inputData.getTripId());
    assertEquals("450", fakeInteractor.inputData.getAmount());
    assertEquals("2026-11-17", fakeInteractor.inputData.getDate());
    assertEquals("2000.0", fakeInteractor.inputData.getSavingsGoal());
  }

  @Test
  void successOpen() {
    controller.open();
    assertTrue(fakeInteractor.openCalled);
  }

  @Test
  void successSelectTrip() {
    controller.selectTrip("trip1");
    assertEquals("trip1", fakeInteractor.selectedTripID);
  }
}
