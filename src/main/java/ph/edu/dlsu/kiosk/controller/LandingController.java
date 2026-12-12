package ph.edu.dlsu.kiosk.controller;

import javafx.fxml.FXML;
import ph.edu.dlsu.kiosk.view.ViewManager;

import java.io.IOException;

public class LandingController {
    private ViewManager viewManager;

    public void initialize(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    @FXML
    private void handleKiosk() throws IOException {
        viewManager.showPlaceOrder();
    }

    @FXML
    private void handleSignIn() throws IOException {
        viewManager.showLogin();
    }
}
