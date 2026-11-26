package main.java.controller;

import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import main.java.database.MenuItemDAO;
import main.java.model.Drink;
import main.java.model.Food;
import main.java.model.MenuItem;

// controller buat halaman manajemen data menu crud
public class MenuManageController {

    @FXML private ComboBox<String> categoryComboBox;
    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private Label detailLabel;
    @FXML private ComboBox<String> detailComboBox;
    @FXML private Label lblStatus;
    @FXML private TableView<MenuItem> menuTable;

    private final ObservableList<MenuItem> menuData = FXCollections.observableArrayList();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    // dipanggil otomatis pas halaman kelola menu dimuat
    // 1. nyambungin menudata ke tableview biar sinkron otomatis
    // 2. ngatur pilihan default dropdown detail buat kategori food dan narik data menu dari db
    // 3. masang listener di tabel biar pas salah satu baris diklik, datanya otomatis ngisi form di atas
    @FXML
    public void initialize() {
        menuTable.setItems(menuData);
        setupDetailOptions("Food");
        loadMenuFromDatabase();

        // listener ketika baris pada tableview dipilih
        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                categoryComboBox.setValue(newVal.getCategory());
                categoryComboBox.setDisable(true); 
                setupDetailOptions(newVal.getCategory());

                codeField.setText(String.valueOf(newVal.getMenuCode()));
                nameField.setText(newVal.getMenuName());
                priceField.setText(String.valueOf(newVal.getMenuPrice()));

                if (newVal instanceof Food) {
                    detailComboBox.setValue(((Food) newVal).getPortion());
                } else if (newVal instanceof Drink) {
                    detailComboBox.setValue(((Drink) newVal).getTemperature());
                }
            }
        });
    }

    // event handler kalau user ganti pilihan di combobox kategori antara food atau drink
    // langsung nyesuain label dan isi opsi
    @FXML
    private void handleCategoryChange() {
        String selectedCategory = categoryComboBox.getValue();
        setupDetailOptions(selectedCategory);
    }

    // ngatur teks label dan pilihan dropdown detail secara dinamis sesuai kategori yang dipilih
    // kalau drink labelnya jadi "penyajian:" dengan opsi cold/hot,
    // kalaw food labelnya jadi "porsi:" dengan opsi regular/large
    private void setupDetailOptions(String category) {
        if ("Drink".equalsIgnoreCase(category)) {
            detailLabel.setText("Penyajian:");
            detailComboBox.setItems(FXCollections.observableArrayList("Cold", "Hot"));
            detailComboBox.setValue("Cold");
        } else {
            detailLabel.setText("Porsi:");
            detailComboBox.setItems(FXCollections.observableArrayList("Regular", "Large"));
            detailComboBox.setValue("Regular");
        }
    }

    // ngambil seluruh data menu dari postgresql terus dimasukin ke menudata 
    // biar langsung muncul di tableview dan ngupdate status koneksi di bawah
    private void loadMenuFromDatabase() {
        try {
            menuData.setAll(menuItemDAO.getAllMenu());
            lblStatus.setText("Status: Connected to PostgreSQL (" + menuData.size() + " menu dimuat)");
        } catch (SQLException e) {
            lblStatus.setText("Status: Gagal memuat database - " + e.getMessage());
            e.printStackTrace();
        }
    }

    // proses nambahin menu baru pas tombol submit diklik
    // baca semua input dari form, bikin objek drink atau food sesuai kategori, cek validasi
    // simpen ke database terus tambahin ke tableview, terus bersihin form.
    @FXML
    private void handleSubmit() {
        try {
            String category = categoryComboBox.getValue();
            int code = Integer.parseInt(codeField.getText().trim());
            String name = nameField.getText().trim();
            int price = Integer.parseInt(priceField.getText().trim());
            String detail = detailComboBox.getValue();

            MenuItem newItem;
            if ("Drink".equalsIgnoreCase(category)) {
                newItem = new Drink(code, name, price, detail);
            } else {
                newItem = new Food(code, name, price, detail);
            }

            if (!newItem.validate()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Pastikan kode > 0, nama terisi, dan harga > 0.");
                return;
            }

            if (menuItemDAO.insertMenu(newItem)) {
                menuData.add(newItem);
                clearForm();
                lblStatus.setText("Status: Menu baru berhasil ditambahkan ke PostgreSQL!");
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Menu berhasil ditambahkan.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Tidak Valid", "Kode Menu dan Harga harus berupa angka!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Gagal menyimpan menu (pastikan Kode Menu belum dipakai):\n" + e.getMessage());
        }
    }

    // proses ngubah data menu yang lagi dipilih di tabel pas tombol update diklik
    // 1. pastiin user udah milih satu baris di tabel dan konfirmasi perubahan
    // 2. ambil nilai baru dari form, update atribut objek selected
    // 3. validasi ulang, kirim query update, refresh tabel, dan reset form
    @FXML
    private void handleUpdate() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Tidak Ada Pilihan", "Pilih baris menu di tabel terlebih dahulu untuk di-update.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Update data menu ini?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() != ButtonType.YES) {
            return;
        }

        try {
            int code = Integer.parseInt(codeField.getText().trim());
            String name = nameField.getText().trim();
            int price = Integer.parseInt(priceField.getText().trim());
            String detail = detailComboBox.getValue();

            selected.setMenuCode(code);
            selected.setMenuName(name);
            selected.setMenuPrice(price);

            if (selected instanceof Food) {
                ((Food) selected).setPortion(detail);
            } else if (selected instanceof Drink) {
                ((Drink) selected).setTemperature(detail);
            }

            if (!selected.validate()) {
                showAlert(Alert.AlertType.WARNING, "Validasi Gagal", "Data menu tidak valid.");
                return;
            }

            if (menuItemDAO.updateMenu(selected)) {
                menuTable.refresh();
                clearForm();
                lblStatus.setText("Status: Data menu berhasil diperbarui!");
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Data menu berhasil di-update.");
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Tidak Valid", "Kode Menu dan Harga harus berupa angka!");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Gagal update menu:\n" + e.getMessage());
        }
    }

    // proses ngehapus data menu yang dipilih di tabel pas tombol delete diklik
    // ngecek seleksi baris, minta konfirmasi yes/no ke user, hapus record di db berdasarkan primary key id-nya
    // lalu hapus item dari list tabel dan kosongin form
    @FXML
    private void handleDelete() {
        MenuItem selected = menuTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Tidak Ada Pilihan", "Pilih baris menu di tabel terlebih dahulu untuk dihapus.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Yakin ingin menghapus '" + selected.getMenuName() + "'?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() != ButtonType.YES) {
            return;
        }

        try {
            if (menuItemDAO.deleteMenu(selected.getId())) {
                menuData.remove(selected);
                clearForm();
                lblStatus.setText("Status: Menu berhasil dihapus dari PostgreSQL!");
                showAlert(Alert.AlertType.INFORMATION, "Sukses", "Menu berhasil dihapus.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Gagal menghapus menu:\n" + e.getMessage());
        }
    }

    // ngebersihin seluruh input form dan ngelepas seleksi baris di tableview,
    // sekaligus ngaktifin lagi combobox kategori biar siap dipake kalau mau input menu baru
    @FXML
    private void clearForm() {
        menuTable.getSelectionModel().clearSelection();
        categoryComboBox.setDisable(false);
        categoryComboBox.setValue("Food");
        setupDetailOptions("Food");
        codeField.clear();
        nameField.clear();
        priceField.clear();
    }

    // helper buat nampilin dialog alert standar dengan tipe, judul, dan isi pesan yang dikirim
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}