package ph.edu.dlsu.kiosk.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.controller.EateryController;
import ph.edu.dlsu.kiosk.controller.LoginController;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.IngredientRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;

import java.io.IOException;

@RequiredArgsConstructor
public class ViewManager {
    private final Stage stage;
    private final AccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final IngredientRepository ingredientRepository;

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
        account = new EateryAccount(
                new Id<>(1),
                new Id<>(1),
                AccountName.of("Andrei", "John", "Sumilang").getValue(),
                Email.of("andrei_sumilang@dlsu.edu.ph").getValue(),
                Password.ofRaw("andrei_sumilang").getValue(),
                PermissionSet.empty()
        );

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

    public void showAdmin() {

    }
}
