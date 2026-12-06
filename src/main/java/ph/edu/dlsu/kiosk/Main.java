package ph.edu.dlsu.kiosk;

import javafx.application.Application;
import javafx.stage.Stage;
import ph.edu.dlsu.kiosk.controller.EateryController;
import ph.edu.dlsu.kiosk.controller.LoginController;
import ph.edu.dlsu.kiosk.controller.eatery.DashboardController;
import ph.edu.dlsu.kiosk.controller.eatery.OrdersController;
import ph.edu.dlsu.kiosk.model.account.variant.EateryPermission;
import ph.edu.dlsu.kiosk.model.menu.Ingredient;
import ph.edu.dlsu.kiosk.model.menu.MenuItem;
import ph.edu.dlsu.kiosk.model.order.Order;
import ph.edu.dlsu.kiosk.model.order.OrderLine;
import ph.edu.dlsu.kiosk.persistence.*;
import ph.edu.dlsu.kiosk.utility.uml.ClassResolver;
import ph.edu.dlsu.kiosk.utility.uml.UMLFormatter;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.util.List;

public class Main extends Application {
    static void main(String[] args) throws Exception {
        List<Class<?>> classes = List.of(DashboardController.class, OrdersController.class, LoginController.class, EateryPermission.class, Ingredient.class, MenuItem.class, Order.class, OrderLine.class, IngredientRepository.class, MenuItemRepository.class, OrderRepository.class, ViewManager.class);
        classes.forEach(UMLFormatter::print);
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        AccountRepository accountRepository = new AccountRepository();
        OrderRepository orderRepository = new OrderRepository();
        MenuItemRepository menuItemRepository = new MenuItemRepository();
        IngredientRepository ingredientRepository = new IngredientRepository();

        ViewManager viewManager = new ViewManager(primaryStage, accountRepository, orderRepository, menuItemRepository, ingredientRepository);
        viewManager.showEatery(null);

        primaryStage.setMinWidth(400.0);
        primaryStage.setMinHeight(400.0);
        primaryStage.setTitle("Kiosk Login");
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
}
