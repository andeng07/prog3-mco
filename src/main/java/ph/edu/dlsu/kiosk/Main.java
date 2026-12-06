package ph.edu.dlsu.kiosk;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ph.edu.dlsu.kiosk.controller.LoginController;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.utility.uml.ClassResolver;
import ph.edu.dlsu.kiosk.utility.uml.UMLFormatter;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {
    static void main(String[] args) throws Exception {
        ClassResolver.fromClasspath().forEach(UMLFormatter::print);
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws IOException {
        AccountRepository repository = new AccountRepository();

        URL fxmlLocation = Main.class.getResource("/view/LoginView.fxml");

        if (fxmlLocation == null) {
            throw new IllegalStateException("Could not find LoginView.fxml on classpath.");
        }

        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.setAccountRepository(repository);

        Scene scene = new Scene(root);

        primaryStage.setTitle("Kiosk Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }
}
