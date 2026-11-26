package main.java.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// class utama buat ngebangun tampilan window javafx
// tugasnya cuma nyiapin stage dan muat layout awal dari file fxml
public class Main extends Application {

    // method wajib hasil override dari class application yang otomatis jalan pas aplikasi javafx mulai.
    // alurnya gini loh lurrrr
    // 1. baca dan muat struktur layout dari file main_window.fxml lewat fxmlloader
    // 2. bungkus layout tersebut ke dalam objek scene, lebar 1050px dan tinggi 650px
    // 3. kasih judul window di primarystage jadi "dinner self-service kiosk", pasang scene-nya, terus tampilin ke layar pake show()
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 650);
        primaryStage.setTitle("Dinner Self-Service Kiosk");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // titik masuk utama program saat file ini dijalankan langsung.
    // manggil method bawaan launch(args) buat ngejalanin siklus hidup javafx sampe akhirnya manggil method start() di atas
    public static void main(String[] args) {
        launch(args);
    }
}