package main.java.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// class utama keranjang belanja sekaligus transaksi aktif yang ngimplementasi interface receipt buat cetak struk html
public class Cart implements Receipt {

    private int id;
    private ArrayList<OrderItem> cart = new ArrayList<>();
    private Customer customer;
    private long receiptNo;
    private int queueNo;
    private LocalDateTime orderTime;

    // konstruktor kosong buat nyiapin keranjang belanja baru pas sesi kiosk dimulai
    public Cart() {
    }

    // ngambil id transaksi dari database
    public int getId() {
        return id;
    }

    // nge-set id transaksi abis data order berhasil masuk ke tabel database
    public void setId(int id) {
        this.id = id;
    }

    // nambahin menu baru ke dalam keranjang dengan jumlah tertentu.
    // 1. tolak kalau objek item-nya null atau jumlah belinya <= 0
    // 2. cek seluruh isi keranjang, kalau kode menunya udah ada di keranjang langsung balikin false biar gak duplikat baris
    // 3. kalau belum ada, bungkus jadi orderitem baru, masukin ke list cart, terus balikin true
    public boolean addOrder(MenuItem item, int quantity) {
        if (item == null || quantity <= 0) {
            return false;
        }
        for (OrderItem io : cart) {
            if (io.getItem().getMenuCode() == item.getMenuCode()) {
                return false;
            }
        }
        cart.add(new OrderItem(item, quantity));
        return true;
    }

    // ngehapus satu item dari keranjang berdasarkan kode menunya.
    // ngeloop pake index, pas ketemu kode menu yang cocok langsung dihapus dari arraylist dan balikin true
    public boolean removeItem(int menuCodeIn) {
        for (int i = 0; i < cart.size(); i++) {
            if (cart.get(i).getItem().getMenuCode() == menuCodeIn) {
                cart.remove(i);
                return true;
            }
        }
        return false;
    }

    // ngubah jumlah beli (orrr aka quantity) dari item yang udah ada di keranjang.
    // kalau newquantity diset 0 atau minus, otomatis dialihin ke removeitem() biar itemnya sekalian kehapus.
    // kalau positif, cari item berdasarkan kodenya lalu update quantity-nya
    public boolean updateItemQuantity(int menuCodeIn, int newQuantity) {
        if (newQuantity <= 0) {
            return removeItem(menuCodeIn);
        }
        for (OrderItem io : cart) {
            if (io.getItem().getMenuCode() == menuCodeIn) {
                io.setQuantity(newQuantity);
                return true;
            }
        }
        return false;
    }

    // ngitung total harga seluruh pesanan di keranjang sebelum ditambah pajak
    // dengan jumlahin (harga satuan * quantity) tiap orderitem
    public int calculateSubtotalBeforeTax() {
        int subtotal = 0;
        for (OrderItem io : cart) {
            subtotal += io.getItem().getMenuPrice() * io.getQuantity();
        }
        return subtotal;
    }

    // ngitung total akumulasi pajak dari semua item di keranjang (pajak satuan * quantity tiap baris)
    public int calculateTotalTax() {
        int totalTax = 0;
        for (OrderItem io : cart) {
            totalTax += io.getItemTax() * io.getQuantity();
        }
        return totalTax;
    }

    // ngitung grand total yang harus dibayar customer termasuk harga pokok + pajak semua item
    public int calculateTotal() {
        int total = 0;
        for (OrderItem io : cart) {
            total += io.getSubtotal();
        }
        return total;
    }

    // ngosongin semua isi keranjang dan ngereset data customer jadi null,
    // dipake abis checkout selesai atau pas user ngeklik tombol batal/reset pesanan
    public void resetCart() {
        cart.clear();
        this.customer = null;
    }

    // ngecek apakah keranjang lagi kosong melompong (true) atau udah ada isinya (false)
    public boolean isEmpty() {
        return cart.isEmpty();
    }

    // ngisi kelengkapan identitas transaksi pas proses checkout:
    // nyimpen objek pembeli, nomor struk, nomor antrean, sekaligus nyatet timestamp waktu transaksi saat ini
    public void setOrderDetails(Customer customer, long receiptNo, int queueNo) {
        this.customer = customer;
        this.receiptNo = receiptNo;
        this.queueNo = queueNo;
        this.orderTime = LocalDateTime.now();
    }

    // ngambil seluruh list orderitem yang lagi ada di keranjang buat ditampilin ke tabel ui
    public ArrayList<OrderItem> getCartItems() {
        return cart;
    }

    // ngambil objek customer yang lagi melakukan transaksi
    public Customer getCustomer() {
        return customer;
    }

    // ngambil nomor struk dalam bentuk angka mentah (long)
    public long getReceiptNo() {
        return receiptNo;
    }

    // ngeformat nomor struk jadi kode standar 5 digit pake awalan t-
    public String getFormattedReceiptNo() {
        return String.format("T-%05d", receiptNo);
    }

    // ngambil nomor antrean pesanan customer
    public int getQueueNo() {
        return queueNo;
    }

    // ngambil waktu transaksi, kalau ordertime kebetulan belum diset (null), otomatis balikin waktu sekarang
    public LocalDateTime getOrderTime() {
        return orderTime != null ? orderTime : LocalDateTime.now();
    }

    // helper internal buat baca seluruh isi file teks (template html atau css) baris demi baris
    // dan nggabungin semuanya jadi satu string utuh
    private String readTextFile(File file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    // helper buat nulis string ke dalam file tujuannn
    private void writeTextFile(File file, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(content);
        }
    }

    // implementasi method dari interface receipt buat bikin file struk transaksi dalam format html:
    // 1. baca file template mentah dari invoice.html
    // 2. looping semua item di keranjang buat ngerakit tag baris tabel html pake <tr> lengkap sama format ribuan
    // 3. ganti semua placeholder di template html dengan data asli transaksi, customer, dan total harga
    // 4. pastiin folder output udah kebikin, terus file css dilempar ke sana biar tampilan struk tetep rapi pas dibuka di browser
    // 5. tulis hasil akhir html ke file "struk_blablabalbalbalall.html" di folder output dan balikin path file-nya
    @Override
    public String generateReceiptHtml() {
        try {
            File templateFile = new File("src/main/resources/Invoice.html");
            String htmlTemplate = readTextFile(templateFile);

            // ngerakit baris-baris tabel pesanan buat disisipin ke bagian {{item_rows}} aka placeholdernya kuy
            StringBuilder rows = new StringBuilder();
            for (OrderItem io : cart) {
                rows.append("<tr>")
                    .append("<td>M").append(io.getOrderMenuCode()).append("</td>")
                    .append("<td>").append(io.getOrderMenuName())
                    .append(" <small>(").append(io.getOrderDetailInfo()).append(")</small></td>")
                    .append("<td>Rp ").append(String.format("%,d", io.getOrderMenuPrice())).append("</td>")
                    .append("<td>Rp ").append(String.format("%,d", io.getItemTax())).append("</td>")
                    .append("<td>").append(io.getQuantity()).append("</td>")
                    .append("<td>Rp ").append(String.format("%,d", io.getSubtotal())).append("</td>")
                    .append("</tr>\n");
            }

            // siapin format tanggal dan jam 
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            String customerName = (customer != null) ? customer.getName() : "-";
            String customerPhone = (customer != null) ? customer.getPhoneNumber() : "-";

            // replace seluruh tag placeholder di template dengan data transaksi yang udah diformat
            String renderedHtml = htmlTemplate
                    .replace("{{RECEIPT_NO}}", getFormattedReceiptNo())
                    .replace("{{QUEUE_NO}}", String.valueOf(queueNo))
                    .replace("{{ORDER_TIME}}", getOrderTime().format(formatter))
                    .replace("{{CUSTOMER_NAME}}", customerName)
                    .replace("{{CUSTOMER_PHONE}}", customerPhone)
                    .replace("{{ITEM_ROWS}}", rows.toString())
                    .replace("{{SUBTOTAL}}", String.format("%,d", calculateSubtotalBeforeTax()))
                    .replace("{{TOTAL_TAX}}", String.format("%,d", calculateTotalTax()))
                    .replace("{{GRAND_TOTAL}}", String.format("%,d", calculateTotal()));

            // bikin folder output kalau belum ada di direktori project
            File outputDir = new File("output");
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }

            // salin file css ke folder output agar styling html tetap terbaca saat dibuka di browser
            File cssSource = new File("src/main/resources/css/styleStruk.css");
            File cssDest = new File(outputDir, "styleStruk.css");
            if (cssSource.exists()) {
                writeTextFile(cssDest, readTextFile(cssSource));
            }

            // simpan hasil render struk html ke folder output dan balikin pathny
            File outputFile = new File(outputDir, "struk_" + getFormattedReceiptNo() + ".html");
            writeTextFile(outputFile, renderedHtml);

            return outputFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}