package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import java.awt.CardLayout;
import javax.swing.JPanel;

/**
 * The View Manager for the program. It listens for property change events in the ViewManagerModel
 * and updates which View should be visible.
 */
public class ViewManager implements ViewManagerModelListener {
  private final CardLayout cardLayout;
  private final JPanel views;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates a {@link ViewManager} with the specified views panel, card layout, and model,
   * and registers it as a listener on {@code viewManagerModel}.
   *
   * @param views the JPanel container holding all application views
   * @param cardLayout the card layout used to switch between views
   * @param viewManagerModel the model managing the current view state.
   */
  public ViewManager(JPanel views, CardLayout cardLayout, ViewManagerModel viewManagerModel) {
    this.views = views;
    this.cardLayout = cardLayout;
    this.viewManagerModel = viewManagerModel;
    this.viewManagerModel.addListener(this);
  }

  @Override
  public void viewChanged() {
    cardLayout.show(views, viewManagerModel.getCurrentViewName());
  }
}
