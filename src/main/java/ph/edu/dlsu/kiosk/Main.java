package ph.edu.dlsu.kiosk;

import javafx.application.Application;
import javafx.stage.Stage;
import ph.edu.dlsu.kiosk.persistence.*;
//import ph.edu.dlsu.kiosk.utility.uml.ClassResolver;
//import ph.edu.dlsu.kiosk.utility.uml.UMLFormatter;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;
import java.util.List;

import java.sql.Connection; //Makes the connection to the database
import java.sql.DriverManager; //uyses the getconnection function to pick specifically which connection
import java.sql.SQLException; //mandatory exception because java
import java.sql.Statement; //where the queries and commands come from
import java.sql.ResultSet; //returns the rows
//sql self tip, use int count always


public class Main extends Application {
    static void main(String[] args) throws Exception {
//        List<Class<?>> classes = ClassResolver.fromClasspath();
//        classes.forEach(UMLFormatter::print);
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {

        //The following are my SQL Databases' hard values. Do not touch this... I think?
        String url = "jdbc:mysql://127.0.0.1:3306/kiosk";
        String databaseName = "root";
        String password = "12537276";

        try{

            Connection connection = DriverManager.getConnection(url,databaseName,password);
            AccountRepository accountRepository = new AccountRepository(connection);
            OrderRepository orderRepository = new OrderRepository(connection);
            MenuItemRepository menuItemRepository = new MenuItemRepository(connection);
            IngredientRepository ingredientRepository = new IngredientRepository(connection);
            EateryRepository eateryRepository = new EateryRepository(connection);




        ViewManager viewManager = new ViewManager(primaryStage, accountRepository, orderRepository, menuItemRepository, ingredientRepository, eateryRepository);

        viewManager.showLogin();

        primaryStage.setMinWidth(400.0);
        primaryStage.setMinHeight(400.0);
        primaryStage.setTitle("Kiosk Login");
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();


        }catch (SQLException e){
            e.printStackTrace();
        }
    }
}
