package main.java.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.InputStream;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import main.java.database.MenuItemDAO;
import main.java.database.OrderDAO;
import main.java.model.Cart;
import main.java.model.Customer;
import main.java.model.Drink;
import main.java.model.Food;
import main.java.model.MenuCatalog;
import main.java.model.MenuItem;
import main.java.model.OrderItem;

// controller utama buat halaman pemesanan self-service kiosk (nampilin katalog menu, filter kategori,
// ngatur isi keranjang belanja, sampe proses checkout & cetak struk html)
public class KioskOrderController {

    @FXML private Button btnFoodCategory;
    @FXML private Button btnDrinkCategory;
    @FXML private Label lblCategoryHeader;
    @FXML private TilePane menuTilePane;

    @FXML private VBox cartItemsContainer;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTax;
    @FXML private Label lblGrandTotal;

    @FXML private TextField customerNameField;
    @FXML private TextField customerPhoneField;

    private final MenuCatalog menuCatalog = new MenuCatalog();
    private final Cart currentCart = new Cart();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    private String activeFilter = "Food";

    // method bawaan javafx yang otomatis jalan pertama kali pas file fxml selesai dimuat.
    // langsung narik daftar menu dari database dan ngerender tampilan awal keranjang yang masih kosong
    @FXML
    public void initialize() {
        loadMenuCatalog();
        refreshCartView();
    }

    // ngambil semua data menu dari postgresql lewat menuitemdao terus disimpen ke objek menucatalog.
    // abis datanya masuk, langsung manggil rendermenucards() biar kartu menunya muncul di layar.
    // kalau koneksi db bermasalah, bakal nampilin popup alert error
    private void loadMenuCatalog() {
        try {
            menuCatalog.setMenuList(menuItemDAO.getAllMenu());
            renderMenuCards();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat daftar menu:\n" + e.getMessage());
        }
    }

    // event handler buat tombol refresh menu di ui, isinya simpel cuma manggil ulang loadmenucatalog()
    // biar kalau admin abis nambah/edit menu di halaman sebelah, datanya langsung ke-update di programf
    @FXML
    private void handleRefreshMenu() {
        loadMenuCatalog();
    }

    // dipanggil pas user ngeklik tombol kategori makanan (food).
    // ngubah filter aktif jadi "food", mindahin class css tombol aktif ke btnfoodcategory,
    // ganti teks judul header, terus gambar ulang kartu menu khusus makanan aja
    @FXML
    private void handleSelectFood() {
        activeFilter = "Food";
        btnFoodCategory.getStyleClass().add("category-btn-active");
        btnDrinkCategory.getStyleClass().remove("category-btn-active");
        lblCategoryHeader.setText("Menu Makanan (Food)");
        renderMenuCards();
    }

    // dipanggil pas user ngeklik tombol kategori minuman (drink).
    // logikanya sama kayak handleselectfood(), cuma sekarang tombol drink yang dikasih highlight aktif
    // dan kartu yang dirender khusus turunan class drink aja
    @FXML
    private void handleSelectDrink() {
        activeFilter = "Drink";
        btnDrinkCategory.getStyleClass().add("category-btn-active");
        btnFoodCategory.getStyleClass().remove("category-btn-active");
        lblCategoryHeader.setText("Menu Minuman (Drinks)");
        renderMenuCards();
    }

    // dipanggil kalau user milih buat nampilin semua menu tanpa filter kategori ("all").
    // ngelepas style aktif dari kedua tombol kategori, ganti judul header, dan nampilin seluruh isi katalog
    @FXML
    private void handleSelectAll() {
        activeFilter = "ALL";
        btnFoodCategory.getStyleClass().remove("category-btn-active");
        btnDrinkCategory.getStyleClass().remove("category-btn-active");
        lblCategoryHeader.setText("Semua Menu Alclerel Diner");
        renderMenuCards();
    }

    // ngebersihin semua kartu menu yang lagi tampil di tilepane, terus ngeloop isi menucatalog.
    // ngecek tipe objek tiap item pake instanceof sesuai pilihan jenis menu yang dipilih user,
    // lalu ngebikin komponen kartu ui-nya satu per satu lewat createmenucard()
    private void renderMenuCards() {
        menuTilePane.getChildren().clear();

        for (MenuItem item : menuCatalog.getMenuList()) {
            if ("Food".equals(activeFilter) && !(item instanceof Food)) {
                continue;
            }
            if ("Drink".equals(activeFilter) && !(item instanceof Drink)) {
                continue;
            }
            menuTilePane.getChildren().add(createMenuCard(item));
        }
    }

    // ngerakit tampilan satu buah kartu menu (vbox) secara programatik buat ditampilin di grid katalog:
    // isinya ada frame gambar produk, label nama menu, info detail (porsi atau suhu),
    // harga satuan, spacer biar tombol '+' selalu rata bawah, sama tombol '+' buat masukin ke keranjang
    private VBox createMenuCard(MenuItem item) {
        VBox card = new VBox();
        card.setPrefWidth(145.0);
        card.setMinWidth(145.0);
        card.setMinHeight(235.0);
        card.getStyleClass().add("menu-card");

        // bingkai foto putih dengan shadow tipis
        ImageView imgView = new ImageView(loadMenuImage(item.getMenuName()));
        imgView.setFitWidth(102.0);
        imgView.setFitHeight(102.0);
        imgView.setPreserveRatio(true);
        imgView.setSmooth(true);

        StackPane imageFrame = new StackPane(imgView);
        imageFrame.setPrefSize(110.0, 110.0);
        imageFrame.setMaxSize(110.0, 110.0);
        imageFrame.getStyleClass().add("menu-image-frame");

        // nama menu
        Label nameLbl = new Label(item.getMenuName());
        nameLbl.setWrapText(true);
        nameLbl.setMaxWidth(122.0);
        nameLbl.getStyleClass().add("menu-card-title");

        // detail porsi (food) atau cold/hot (drink)
        Label detailLbl = new Label(item.getDetailInfo());
        detailLbl.getStyleClass().add("menu-card-detail");

        // harga
        Label priceLbl = new Label("Rp " + String.format("%,d", item.getMenuPrice()));
        priceLbl.getStyleClass().add("menu-card-price");

        // spacer agar tombol '+' selalu menempel rata di pojok kanan bawah kartu
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("+");
        addBtn.getStyleClass().add("circle-action-btn");
        addBtn.setOnAction(e -> handleQuickAddToCart(item));

        HBox bottomRow = new HBox(addBtn);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(imageFrame, nameLbl, detailLbl, priceLbl, spacer, bottomRow);
        return card;
    }

    // nyari file gambar yang cocok di folder resources berdasarkan kata kunci dari nama menu di database.
    // misalnya nama menunya mengandung "nasi" dan "dada", otomatis diarahkan ke file nasidada.jpg/png.
    // kalau menu baru gak punya foto spesifik, bakal fallback ke gambar logo default biar gak kosong/error
    private Image loadMenuImage(String menuName) {
        String lower = menuName.toLowerCase();
        String fileKey;

        if (lower.contains("nasi") && lower.contains("dada")) {
            fileKey = "nasidada";
        } else if (lower.contains("nasi") && lower.contains("paha")) {
            fileKey = "nasipaha";
        } else if (lower.contains("dada")) {
            fileKey = "dada";
        } else if (lower.contains("paha")) {
            fileKey = "paha";
        } else if (lower.contains("nasi")) {
            fileKey = "nasi";
        } else if (lower.contains("sup")) {
            fileKey = "sup";
        } else if (lower.contains("burger") && lower.contains("ayam")) {
            fileKey = "burgerayam";
        } else if (lower.contains("burger") && lower.contains("daging")) {
            fileKey = "burgerdaging";
        } else if (lower.contains("teh") && (lower.contains("hangat") || lower.contains("hot") || lower.contains("panas"))) {
            fileKey = "tehhangat";
        } else if (lower.contains("teh")) {
            fileKey = "tehdingin";
        } else if (lower.contains("cokelat") || lower.contains("coklat")) {
            fileKey = "cokelat";
        } else if (lower.contains("soda") || lower.contains("cola")) {
            fileKey = "soda";
        } else if (lower.contains("air") || lower.contains("mineral")) {
            fileKey = "airmineral";
        } else {
            fileKey = lower.replaceAll("[^a-z0-9]", "");
        }

        String[] candidatePaths = {
            "/main/resources/images/" + fileKey + ".jpg",
            "/main/resources/images/" + fileKey + ".png",
            "/main/resources/images/oopUI-logoIcon.png"
        };

        for (String path : candidatePaths) {
            InputStream stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                return new Image(stream);
            }
        }
        return null;
    }

    // aksi pas tombol '+' di kartu menu diklik: nyoba masukin menu dengan qty 1 ke currentcart.
    // kalau addorder() balikin false (artinya menu itu udah ada di keranjang), maka dicari item-nya
    // terus jumlah belinya langsung ditambah 1, abis itu tampilan keranjang di-refresh
    private void handleQuickAddToCart(MenuItem item) {
        // jika belum ada di keranjang tambahkan qty 1, jika sudah ada otomatis tambah +1
        boolean added = currentCart.addOrder(item, 1);
        if (!added) {
            for (OrderItem oi : currentCart.getCartItems()) {
                if (oi.getMenuCode() == item.getMenuCode()) {
                    currentCart.updateItemQuantity(item.getMenuCode(), oi.getQuantity() + 1);
                    break;
                }
            }
        }
        refreshCartView();
    }

    // ngerender ulang panel keranjang di sisi kanan layar setiap kali ada perubahan item atau qty.
    // kalau keranjang masih kosong bakal nampilin teks petunjuk, kalau ada isinya bakal ngebikin baris item
    // satu per satu, sekaligus ngitung ulang dan nampilin angka subtotal, total pajak, dan grand total
    private void refreshCartView() {
        cartItemsContainer.getChildren().clear();

        if (currentCart.isEmpty()) {
            Label emptyLbl = new Label("Keranjang masih kosong.\nKlik tombol (+) pada menu untuk memesan.");
            emptyLbl.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 12px;");
            cartItemsContainer.getChildren().add(emptyLbl);
        } else {
            for (OrderItem oi : currentCart.getCartItems()) {
                cartItemsContainer.getChildren().add(createCartRow(oi));
            }
        }

        lblSubtotal.setText("Rp " + String.format("%,d", currentCart.calculateSubtotalBeforeTax()));
        lblTax.setText("Rp " + String.format("%,d", currentCart.calculateTotalTax()));
        lblGrandTotal.setText("Rp " + String.format("%,d", currentCart.calculateTotal()));
    }

    // ngebikin satu baris ui (hbox) buat tiap item di keranjang belanja:
    // bagian kirinya kapsul putih berisi nama menu, harga satuan, dan jumlah beli (misal 2x),
    // bagian kanannya ada 3 tombol aksi bulat: '+' (tambah qty), '-' (kurangin qty), dan 'x' (hapus item)
    private HBox createCartRow(OrderItem oi) {
        HBox row = new HBox(6.0);
        row.setAlignment(Pos.CENTER_LEFT);

        // kapsul putih berisi nama menu, harga satuan, dan jumlah (5x)
        HBox pill = new HBox(8.0);
        pill.setAlignment(Pos.CENTER_LEFT);
        pill.getStyleClass().add("cart-item-pill");
        HBox.setHgrow(pill, Priority.ALWAYS);

        Label nameLbl = new Label(oi.getMenuName());
        nameLbl.getStyleClass().add("cart-item-name");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label metaLbl = new Label(String.format("(Rp %,d) (%dx)", oi.getOrderMenuPrice(), oi.getQuantity()));
        metaLbl.getStyleClass().add("cart-item-meta");

        pill.getChildren().addAll(nameLbl, spacer, metaLbl);

        // 3 tombol bulat oren + - x (tetot)
        Button plusBtn = new Button("+");
        plusBtn.getStyleClass().add("circle-action-btn");
        plusBtn.setOnAction(e -> {
            currentCart.updateItemQuantity(oi.getMenuCode(), oi.getQuantity() + 1);
            refreshCartView();
        });

        Button minusBtn = new Button("-");
        minusBtn.getStyleClass().add("circle-action-btn");
        minusBtn.setOnAction(e -> {
            currentCart.updateItemQuantity(oi.getMenuCode(), oi.getQuantity() - 1);
            refreshCartView();
        });

        Button removeBtn = new Button("x");
        removeBtn.getStyleClass().add("circle-action-btn");
        removeBtn.setOnAction(e -> {
            currentCart.removeItem(oi.getMenuCode());
            refreshCartView();
        });

        row.getChildren().addAll(pill, plusBtn, minusBtn, removeBtn);
        return row;
    }

    // ngatur seluruh alur transaksi pas tombol checkout diklik
    // 1. pastiin keranjang gak kosong dan data customer (nama & no hp 8-15 digit) lolos validasi
    // 2. munculin dialog konfirmasi ke user beserta total tagihannya
    // 3. simpen transaksi ke postgresql buat dapetin nomor struk & antrean
    // 4. generate file struk html dan otomatis buka di browser default
    // 5. reset keranjang dan bersihin form input customer buat pembeli berikutnya
    @FXML
    private void handleCheckout() {
        if (currentCart.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Keranjang Kosong", "Pilih minimal satu menu sebelum melakukan checkout.");
            return;
        }

        String custName = customerNameField.getText().trim();
        String custPhone = customerPhoneField.getText().trim();
        Customer customer = new Customer(custName, custPhone);

        if (!customer.validate()) {
            showAlert(Alert.AlertType.WARNING, "Data Pelanggan Tidak Valid",
                    "Pastikan Nama Pelanggan terisi dan No. Telepon berupa 8–15 digit angka.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Proses checkout atas nama " + custName + " dengan total Rp "
                + String.format("%,d", currentCart.calculateTotal()) + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();

        if (confirm.getResult() != ButtonType.YES) {
            return;
        }

        try {
            currentCart.setOrderDetails(customer, 0, 0);
            boolean saved = orderDAO.saveOrder(currentCart);

            if (saved) {
                String receiptHtmlPath = currentCart.generateReceiptHtml();

                showAlert(Alert.AlertType.INFORMATION, "Checkout Berhasil!",
                        "Pesanan berhasil diproses!\n"
                        + "ID Struk : " + currentCart.getFormattedReceiptNo() + "\n"
                        + "No. Antrean : #" + currentCart.getQueueNo());

                if (receiptHtmlPath != null && Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new File(receiptHtmlPath));
                }

                currentCart.resetCart();
                customerNameField.clear();
                customerPhoneField.clear();
                refreshCartView();
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Checkout Gagal", "Terjadi kesalahan:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // helper kecil buat nampilin popup alert javafx (info, warning, atau error) biar gak nulis ulang kode alert berkali-kali
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}