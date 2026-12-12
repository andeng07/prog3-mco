package ph.edu.dlsu.kiosk;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.CategoryRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.LocationRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main extends Application {
    private Connection connection;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        System.out.println(Password.ofRaw("eatery_worker").getValue());

        String url = "jdbc:mysql://127.0.0.1:3306/kiosk";
        String name = "root";
        String password = "andrei_sumilang";

        try {
            connection = DriverManager.getConnection(url, name, password);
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
        LocationRepository locationRepository = new LocationRepository(connection);
        CategoryRepository categoryRepository = new CategoryRepository(connection);
        EateryRepository eateryRepository = new EateryRepository(connection);

        ViewManager viewManager = new ViewManager(
                primaryStage,
                accountRepository,
                orderRepository,
                menuItemRepository,
                locationRepository,
                categoryRepository,
                eateryRepository
        );

        primaryStage.setMinWidth(760.0);
        primaryStage.setMinHeight(600.0);
        primaryStage.setTitle("Stationary Eatery Kiosk");
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);

        viewManager.showLanding();
        primaryStage.show();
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
