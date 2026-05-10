package auction.controller;

import auction.view.MainDashboardView;
import javafx.stage.Stage;

public class DashboardController {
    private MainDashboardView view;

    public DashboardController(MainDashboardView view) {
        this.view = view;
        initEventHandlers();
    }

    private void initEventHandlers() {
        view.getBtnLogout().setOnAction(event -> {
            try {
                Stage stage = (Stage) view.getBtnLogout().getScene().getWindow();
                new auction.view.AuctionApp().start(stage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        view.getBtnViewProfile().setOnAction(event -> {
        });
    }
}