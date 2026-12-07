package use_case.daily_budget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DailyBudgetTripOptionTest {
  @Test
  void exposesItsTripDetailsAndDisplayLabel() {
    final LocalDate start = LocalDate.of(2027, 2, 13);
    final LocalDate end = LocalDate.of(2027, 2, 19);
    final DailyBudgetTripOptionOutputData option =
        new DailyBudgetTripOptionOutputData("tokyo", "Tokyo — Japan", start, end);

    assertEquals("tokyo", option.getId());
    assertEquals(start, option.getStart());
    assertEquals(end, option.getEnd());
    assertEquals("Tokyo — Japan", option.toString());
  }
}
