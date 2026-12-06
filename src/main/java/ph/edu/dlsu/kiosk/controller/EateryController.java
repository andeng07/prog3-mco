package ph.edu.dlsu.kiosk.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.Setter;
import ph.edu.dlsu.kiosk.controller.eatery.*;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.IngredientRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;

public class EateryController {
    @Setter
    private ViewManager viewManager;

    @FXML
    private StackPane contentStackPane;

    @FXML
    private VBox dashboard;
    @FXML
    private VBox orders;
    @FXML
    private VBox menu;
    @FXML
    private VBox accounts;
    @FXML
    private VBox statistics;
    @FXML
    private ScrollPane settings;

    @FXML
    private DashboardController dashboardController;
    @FXML
    private OrdersController ordersController;
    @FXML
    private MenuController menuController;
    @FXML
    private AccountsController accountsController;

    @FXML
    private void initialize() {
        showPage(dashboard);
    }

    private void showPage(Node page) {
        page.setVisible(true);
        page.setManaged(true);

        contentStackPane.getChildren().setAll(page);
    }

    public void initializePages(EateryAccount account, OrderRepository orderRepository, MenuItemRepository menuItemRepository, IngredientRepository ingredientRepository, AccountRepository accountRepository) {
        dashboardController.initialize(account, orderRepository);
        ordersController.initialize(account, orderRepository);
        menuController.initialize(account, menuItemRepository, ingredientRepository);
        accountsController.initialize(account, accountRepository);
    }

    @FXML
    private void handleShowDashboard() {
        showPage(dashboard);
    }

    @FXML
    private void handleShowOrders() {
        showPage(orders);
    }

    @FXML
    private void handleShowMenu() {
        showPage(menu);
    }

    @FXML
    private void handleShowAccounts() {
        showPage(accounts);
    }

    @FXML
    private void handleShowStatistics() {
        showPage(statistics);
    }

    @FXML
    private void handleShowSettings() {
        showPage(settings);
    }

    @FXML
    private void handleSignOut() throws IOException {
        viewManager.showLogin();
    }
}
