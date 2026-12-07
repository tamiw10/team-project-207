package use_case.login;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.signup.SignupViewModel;
import org.junit.jupiter.api.Test;

class LoginInteractorTest {
    private ViewManagerModel viewManagerModel;

  @Test
  void successTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    LoginUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // For the success test, we need to add Paul to the data access repository before we log in.
    UserFactory factory = new UserFactory();
    User user = factory.create("Paul", "password");
    userRepository.save(user);

    // This creates a successPresenter that tests whether the test case is as we expect.
    LoginOutputBoundary successPresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            assertEquals("Paul", user.getUsername());
            assertEquals("Paul", userRepository.getCurrentUsername());
          }

          @Override
          public void prepareFailView(String error) {
            fail("Use case failure is unexpected.");
          }

          @Override
          public void switchToSignUpView() {
              assert(viewManagerModel.getCurrentViewName().equals(SignupViewModel.VIEW_NAME));
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, successPresenter);
    interactor.execute(inputData);
  }

  @Test
  void failurePasswordMismatchTest() {
    LoginInputData inputData = new LoginInputData("Paul", "wrong");
    LoginUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // For this failure test, we need to add Paul to the data access repository before we log in,
    // and
    // the passwords should not match.
    UserFactory factory = new UserFactory();
    User user = factory.create("Paul", "password");
    userRepository.save(user);

    // This creates a presenter that tests whether the test case is as we expect.
    LoginOutputBoundary failurePresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("Incorrect password for \"Paul\".", error);
          }

          @Override
          public void switchToSignUpView() {
              assert(viewManagerModel.getCurrentViewName().equals(SignupViewModel.VIEW_NAME));
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }

  @Test
  void failureUserDoesNotExistTest() {
    LoginInputData inputData = new LoginInputData("Paul", "password");
    LoginUserDataAccessInterface userRepository = new InMemoryUserDataAccessObject();

    // Add Paul to the repo so that when we check later they already exist

    // This creates a presenter that tests whether the test case is as we expect.
    LoginOutputBoundary failurePresenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            // this should never be reached since the test case should fail
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            assertEquals("Paul: Account does not exist.", error);
          }

          @Override
          public void switchToSignUpView() {
              assert(viewManagerModel.getCurrentViewName().equals(SignupViewModel.VIEW_NAME));
          }
        };

    LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
    interactor.execute(inputData);
  }

  @Test
  void switchToSignUpViewTellsThePresenter() {
    boolean[] switched = new boolean[1];
    LoginOutputBoundary presenter =
        new LoginOutputBoundary() {
          @Override
          public void prepareSuccessView(LoginOutputData user) {
            fail("Use case success is unexpected.");
          }

          @Override
          public void prepareFailView(String error) {
            fail("Use case failure is unexpected.");
          }

          @Override
          public void switchToSignUpView() {
            switched[0] = true;
          }
        };

    new LoginInteractor(new InMemoryUserDataAccessObject(), presenter).switchToSignUpView();

    assertTrue(switched[0]);
  }
}
