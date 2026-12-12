package ph.edu.dlsu.kiosk.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import ph.edu.dlsu.kiosk.controller.AdminController;
import ph.edu.dlsu.kiosk.controller.EateryController;
import ph.edu.dlsu.kiosk.controller.LandingController;
import ph.edu.dlsu.kiosk.controller.LoginController;
import ph.edu.dlsu.kiosk.controller.kiosk.PlaceOrderController;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.CategoryRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.LocationRepository;
import ph.edu.dlsu.kiosk.persistence.MenuItemRepository;
import ph.edu.dlsu.kiosk.persistence.OrderRepository;

import java.io.IOException;

@RequiredArgsConstructor
public class ViewManager {
    private final Stage stage;
    private final AccountRepository accountRepository;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final LocationRepository locationRepository;
    private final CategoryRepository categoryRepository;
    private final EateryRepository eateryRepository;

    public void showLanding() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/landing-view.fxml")
        );

        Parent root = loader.load();

        LandingController controller = loader.getController();
        controller.initialize(this);

        setScene(root);
    }

    public void showLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/login-view.fxml")
        );

        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.setAccountRepository(accountRepository);
        controller.setViewManager(this);

        setScene(root);
    }

    public void showEatery(EateryAccount account) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/eatery-view.fxml")
        );

        Parent root = loader.load();

        EateryController controller = loader.getController();
        controller.setViewManager(this);
        controller.initializePages(
                account,
                orderRepository,
                menuItemRepository,
                categoryRepository,
                accountRepository,
                eateryRepository
        );

        setScene(root);
    }

    public void showAdmin(AdminAccount adminAccount) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/admin-view.fxml")
        );

        Parent root = loader.load();

        AdminController controller = loader.getController();
        controller.setViewManager(this);
        controller.initialize(eateryRepository, locationRepository, accountRepository);

        setScene(root);
    }

    public void showPlaceOrder() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/kiosk/place-order.fxml")
        );

        Parent root = loader.load();

        PlaceOrderController controller = loader.getController();
        controller.initialize(
                eateryRepository,
                menuItemRepository,
                categoryRepository,
                orderRepository,
                this
        );

        setScene(root);
    }

    private void setScene(Parent root) {
        stage.setScene(new Scene(root));
    }
}
