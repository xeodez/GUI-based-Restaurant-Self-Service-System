package main.java.database;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import main.java.model.Cart;
import main.java.model.Customer;
import main.java.model.OrderItem;

// data access object (dao) buat nyimpen data transaksi checkout dari keranjang (cart) ke database postgresql
public class OrderDAO {

    // ngambil nomor antrean berikutnya buat transaksi baru.
    // query-nya nyari nilai queue_no paling gede di tabel orders terus ditambah 1.
    // fungsi coalesce(..., 0) dipake biar kalau tabel orders masih kosong (max-nya null), nilainya dianggap 0 sehingga antrean mulai dari 1
    public int getNextQueueNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(queue_no), 0) + 1 AS next_queue FROM public.orders";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("next_queue");
            }
        }
        return 1;
    }

    // nyimpen seluruh rangkaian transaksi checkout ke tabel customer dan tabel orders dalam satu transaksi database.
    // alurnya dibungkus conn.setautocommit(false) biar kalau ada yang gagal langsung rollback:
    // 1. validasi awal pastiin keranjang gak null/kosong dan objek customer udah ada
    // 2. ambil nomor antrean baru dan waktu transaksi sekarang, lalu insert data nama & no hp ke public.customer
    //    buat dapetin auto-increment customer_id
    // 3. looping semua item di keranjang buat ngumpulin id menu ke productids dan jumlah beli per item ke productquantities
    //    (keduanya diubah jadi sql array integer[] yang urutannya sejajar), sekaligus ngerakit teks ringkasan items_detail
    // 4. insert data transaksi ke public.orders pake receipt_no sementara ("temp"), lalu tangkep id order yang baru kebentuk
    // 5. masukin orderid dan queueno ke objek cart lewat setorderdetails() biar nomor struknya keformat jadi "t-xxxxx",
    //    terus update kolom receipt_no di tabel orders pake kode struk yang udah jadi tersebut
    // 6. jalanin conn.commit() biar semua perubahan permanen di database
    public boolean saveOrder(Cart cart) throws SQLException {
        if (cart == null || cart.isEmpty() || cart.getCustomer() == null) {
            return false;
        }

        String insertCustomerSql = "INSERT INTO public.customer (name, phone_number) VALUES (?, ?)";
        String insertOrderSql = "INSERT INTO public.orders "
                + "(receipt_no, queue_no, order_time, customer_id, list_produk, jumlah_produk, items_detail, total_amount) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String updateReceiptSql = "UPDATE public.orders SET receipt_no = ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int queueNo = getNextQueueNumber();
                LocalDateTime now = LocalDateTime.now();
                Customer customer = cart.getCustomer();

                // tahap 1: simpen data pelanggan baru dan ambil primary key id-nya
                int customerId;
                try (PreparedStatement pstmtCust = conn.prepareStatement(insertCustomerSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmtCust.setString(1, customer.getName());
                    pstmtCust.setString(2, customer.getPhoneNumber());
                    pstmtCust.executeUpdate();

                    try (ResultSet rsCust = pstmtCust.getGeneratedKeys()) {
                        if (rsCust.next()) {
                            customerId = rsCust.getInt(1);
                            customer.setId(customerId);
                        } else {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // tahap 2: siapin dua array integer[] yang sejajar (id produk dan jumlah per item) serta teks ringkasan pesanan
                ArrayList<Integer> productIds = new ArrayList<>();
                ArrayList<Integer> productQuantities = new ArrayList<>();
                StringBuilder itemsSummary = new StringBuilder();

                for (OrderItem oi : cart.getCartItems()) {
                    productIds.add(oi.getItem().getId());
                    productQuantities.add(oi.getQuantity());

                    if (itemsSummary.length() > 0) {
                        itemsSummary.append("; ");
                    }
                    itemsSummary.append("M").append(oi.getOrderMenuCode())
                                .append(" ").append(oi.getOrderMenuName())
                                .append(" x").append(oi.getQuantity());
                }

                Array sqlProductArray = conn.createArrayOf("integer", productIds.toArray(new Integer[0]));
                Array sqlQuantityArray = conn.createArrayOf("integer", productQuantities.toArray(new Integer[0]));

                // tahap 3: insert data order buat dapetin order_id yang bakal dijadiin nomor struk
                int orderId;
                try (PreparedStatement pstmtOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmtOrder.setString(1, "TEMP");
                    pstmtOrder.setInt(2, queueNo);
                    pstmtOrder.setTimestamp(3, Timestamp.valueOf(now));
                    pstmtOrder.setInt(4, customerId);
                    pstmtOrder.setArray(5, sqlProductArray);
                    pstmtOrder.setArray(6, sqlQuantityArray);
                    pstmtOrder.setString(7, itemsSummary.toString());
                    pstmtOrder.setInt(8, cart.calculateTotal());
                    pstmtOrder.executeUpdate();

                    try (ResultSet rsOrder = pstmtOrder.getGeneratedKeys()) {
                        if (rsOrder.next()) {
                            orderId = rsOrder.getInt(1);
                            cart.setId(orderId);
                            cart.setOrderDetails(customer, orderId, queueNo);
                        } else {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // tahap 4: update kolom receipt_no dengan format resmi "t-xxxxx" berdasarkan orderid yang baru dapet
                try (PreparedStatement pstmtUpd = conn.prepareStatement(updateReceiptSql)) {
                    pstmtUpd.setString(1, cart.getFormattedReceiptNo());
                    pstmtUpd.setInt(2, orderId);
                    pstmtUpd.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}