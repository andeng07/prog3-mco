package ph.edu.dlsu.kiosk.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.controller.AdminController;
import ph.edu.dlsu.kiosk.controller.EateryController;
import ph.edu.dlsu.kiosk.controller.LoginController;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.persistence.*;

import java.io.IOException;

@RequiredArgsConstructor
public class ViewManager {
    private final Stage stage;
    private final AccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final IngredientRepository ingredientRepository;
    private final EateryRepository eateryRepository;

    public void showLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/login-view.fxml")
        );

        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.setAccountRepository(accountRepository);
        controller.setViewManager(this);

        stage.setScene(new Scene(root));
        stage.show();
    }

    public void showEatery(EateryAccount account) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/eatery-view.fxml")
        );

        Parent root = loader.load();

        EateryController controller = loader.getController();
        controller.setViewManager(this);
        controller.initializePages(account, orderRepository, menuItemRepository, ingredientRepository, accountRepository);

        stage.setScene(new Scene(root));
        stage.show();
    }

    public void showAdmin(AdminAccount adminAccount) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/admin-view.fxml")
        );

        Parent root = loader.load();

        AdminController controller = loader.getController();
        controller.setViewManager(this);
        controller.initialize(eateryRepository, accountRepository);

        stage.setScene(new Scene(root));
        stage.show();

    }
}
