package ph.edu.dlsu.kiosk.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import lombok.Setter;
import ph.edu.dlsu.kiosk.controller.admin.EateriesController;
import ph.edu.dlsu.kiosk.persistence.AccountRepository;
import ph.edu.dlsu.kiosk.persistence.EateryRepository;
import ph.edu.dlsu.kiosk.persistence.LocationRepository;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;

public class AdminController {
    public Button eateriesNavButton;
    @Setter
    private ViewManager viewManager;

    @FXML private StackPane contentStackPane;
    @FXML private VBox eateries;
    @FXML private EateriesController eateriesController;

    @FXML
    private void initialize() {
        contentStackPane.getChildren().setAll(eateries);
    }

    public void initialize(
            EateryRepository eateryRepository,
            LocationRepository locationRepository,
            AccountRepository accountRepository
    ) {
        eateriesController.initialize(
                eateryRepository,
                locationRepository,
                accountRepository
        );
    }

    @FXML
    private void handleShowEateries() {
        contentStackPane.getChildren().setAll(eateries);
    }

    @FXML
    private void handleSignOut() throws IOException {
        viewManager.showLanding();
    }
}
