package ph.edu.dlsu.kiosk.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import lombok.Setter;
import ph.edu.dlsu.kiosk.controller.eatery.AccountsController;
import ph.edu.dlsu.kiosk.controller.eatery.DashboardController;
import ph.edu.dlsu.kiosk.controller.eatery.MenuController;
import ph.edu.dlsu.kiosk.controller.eatery.OrdersController;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.CategoryRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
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
    private Label eateryTitleLabel;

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

    public void initializePages(
            EateryAccount account,
            OrderRepository orderRepository,
            MenuItemRepository menuItemRepository,
            CategoryRepository categoryRepository,
            AccountRepository accountRepository,
            EateryRepository eateryRepository
    ) {
        eateryRepository.getEatery(account.getEateryId()).ifPresent(eatery ->
                eateryTitleLabel.setText(eatery.getName().getValue())
        );

        dashboardController.initialize(account, orderRepository, eateryRepository);
        ordersController.initialize(account, orderRepository);
        menuController.initialize(account, menuItemRepository, categoryRepository);
        accountsController.initialize(account, accountRepository);
    }

    @FXML
    private void handleShowDashboard() {
        dashboardController.refresh();
        showPage(dashboard);
    }

    @FXML
    private void handleShowOrders() {
        ordersController.refresh();
        showPage(orders);
    }

    @FXML
    private void handleShowMenu() {
        menuController.refresh();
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
        viewManager.showLanding();
    }
}
