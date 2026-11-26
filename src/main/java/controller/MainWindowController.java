package main.java.controller;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;

// controller buat window utama (main_window.fxml) yang pake layout borderpane.
// tugasnya ngatur perpindahan tampilan di bagian tengah layar antara mode kiosk order dan mode kelola menu
public class MainWindowController {

    @FXML private BorderPane rootPane;

    // jalan otomatis pas aplikasi baru kebuka, langsung nampilin halaman pemesanan kiosk sebagai tampilan default
    @FXML
    public void initialize() {
        loadCenterView("/main/resources/kiosk_order.fxml");
    }

    // handler menu navigasi buat balik lagi ke tampilan pemesanan customer (kiosk_order.fxml)
    @FXML
    private void handleOpenKiosk() {
        loadCenterView("/main/resources/kiosk_order.fxml");
    }

    // handler menu navigasi buat pindah ke halaman admin crud menu (menu_manage.fxml)
    @FXML
    private void handleOpenManageMenu() {
        loadCenterView("/main/resources/menu_manage.fxml");
    }

    // event handler menu exit buat nutup aplikasi
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    // helper internal buat muat file fxml berdasarkan pathny
    private void loadCenterView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            rootPane.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}