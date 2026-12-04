package app;

import javax.swing.JFrame;
import view.Theme;

/** The Main class. */
public class Main {
  /** The main method. */
  public static void main(String[] args) {
    Theme.install();
    AppBuilder appBuilder = new AppBuilder();
    JFrame application =
        appBuilder
            .addLoginView()
            .addSignupView()
            .addLoggedInView()
            .addAddExpenseView()
            .addCreateTripView()
            .addTripView()
            .addDailyBudgetView()
            .addActivitiesView()
            .addSignupUseCase()
            .addLoginUseCase()
            .addLogContributionView()
            .addChangePasswordUseCase()
            .addLogoutUseCase()
            .addLogContributionUseCase()
            .addLogExpenseUseCase()
            .addCreateTripUseCase()
            .addDailyBudgetUseCase()
            .addVoteUseCase()
            .addSuggestIdeaUseCase()
            .build();

    application.pack();
    application.setLocationRelativeTo(null);
    application.setVisible(true);
  }
}
