package ph.edu.dlsu.kiosk;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import ph.edu.dlsu.kiosk.persistence.*;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

public class Main extends Application {
    private Connection connection;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {

        String url = "jdbc:mysql://127.0.0.1:3306/kiosk";
        String name = "root";
        String password = "12537276";

        try {
            connection = DriverManager.getConnection(url,name,password);





        } catch (SQLException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Could not connect to MySQL");
            alert.setContentText(
                    e.getMessage()
                            + "\n\nCheck that MySQL is running, that database/schema.sql was executed,"
                            + " and that kiosk.properties has the right user and password."
            );
            alert.showAndWait();

            Platform.exit();
            return;
        }

        AccountRepository accountRepository = new AccountRepository(connection);
        OrderRepository orderRepository = new OrderRepository(connection);
        MenuItemRepository menuItemRepository = new MenuItemRepository(connection);
        IngredientRepository ingredientRepository = new IngredientRepository(connection);
        EateryRepository eateryRepository = new EateryRepository(connection);
        CustomerRepository customerRepository = new CustomerRepository(connection);

        ViewManager viewManager = new ViewManager(
                primaryStage,
                accountRepository,
                orderRepository,
                menuItemRepository,
                ingredientRepository,
                eateryRepository,
                customerRepository
        );

        viewManager.showLogin();

        primaryStage.setMinWidth(400.0);
        primaryStage.setMinHeight(400.0);
        primaryStage.setTitle("Stationary Eatery Kiosk");
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();
        customer();
    }

    public void customer() throws IOException {


        Stage customerStage = new Stage();

        AccountRepository accountRepository = new AccountRepository(connection);
        OrderRepository orderRepository = new OrderRepository(connection);
        MenuItemRepository menuItemRepository = new MenuItemRepository(connection);
        IngredientRepository ingredientRepository = new IngredientRepository(connection);
        EateryRepository eateryRepository = new EateryRepository(connection);
        CustomerRepository customerRepository = new CustomerRepository(connection);

        ViewManager viewManager = new ViewManager(
                customerStage,
                accountRepository,
                orderRepository,
                menuItemRepository,
                ingredientRepository,
                eateryRepository,
                customerRepository
        );

        viewManager.showCustomerEntry();
        customerStage.setMinWidth(400.0);
        customerStage.setMinHeight(400.0);
        customerStage.setTitle("Stationary Eatery Kiosk");
        customerStage.setResizable(true);
        customerStage.setMaximized(true);
        customerStage.show();
    }

    @Override
    public void stop() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
