package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import main.java.model.Drink;
import main.java.model.Food;
import main.java.model.MenuItem;

// data access object khusus buat ngurusin semua query crud ke tabel menu_item
// beserta tabel turunannya food dan drink
public class MenuItemDAO {

    // ngambil seluruh daftar menu dari database dan ngebungkusnya jadi arraylist<menuitem>.
    // alurnya gini..........
    // 1. jalanin query left join yang nggabungin tabel induk public.menu_item sama tabel anak public.food dan public.drink,
    //    diurutin dari kode menu paling kecil (asc)
    // 2. looping tiap baris hasil query (resultset), baca kolom umumnya (id, menu_code, menu_name, menu_price, category)
    // 3. cek kolom category-nya: kalau "food", bikin objek food lengkap sama kolom portion (default "regular" kalau null);
    //    kalau "drink", bikin objek drink lengkap sama kolom temperature (default "cold" kalau null)
    // 4. balikin list campuran objek food dan drink tersebut ke controller (kioskordercontroller & menumanagecontroller)
    public ArrayList<MenuItem> getAllMenu() throws SQLException {
        ArrayList<MenuItem> list = new ArrayList<>();
        String sql = "SELECT m.id, m.menu_code, m.menu_name, m.menu_price, m.category, "
                   + "f.portion, d.temperature "
                   + "FROM public.menu_item m "
                   + "LEFT JOIN public.food f ON m.id = f.food_id "
                   + "LEFT JOIN public.drink d ON m.id = d.drink_id "
                   + "ORDER BY m.menu_code ASC";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int code = rs.getInt("menu_code");
                String name = rs.getString("menu_name");
                int price = rs.getInt("menu_price");
                String category = rs.getString("category");

                if ("Food".equalsIgnoreCase(category)) {
                    String portion = rs.getString("portion");
                    list.add(new Food(id, code, name, price, portion != null ? portion : "Regular"));
                } else if ("Drink".equalsIgnoreCase(category)) {
                    String temperature = rs.getString("temperature");
                    list.add(new Drink(id, code, name, price, temperature != null ? temperature : "Cold"));
                }
            }
        }
        return list;
    }

    // nyimpen data menu baru ke dua tabel sekaligus (tabel induk menu_item + tabel anak food/drink).
    // pake transaksi manual (setautocommit(false)) biar kalau insert ke tabel anak gagal, data di tabel induk ikut dibatalin (rollback).
    // langkah2ny
    // 1. insert data umum ke public.menu_item sambil minta id auto-increment yang baru kebentuk (return_generated_keys)
    // 2. tangkep id barunya terus pasang ke objek item lewat item.setid(newid)
    // 3. cek tipe objeknya pake instanceof: kalau food, insert newid + portion ke public.food;
    //    kalau drink, insert newid + temperature ke public.drink
    // 4. kalau semua lancar baru jalanin conn.commit() dan balikin true
    public boolean insertMenu(MenuItem item) throws SQLException {
        String insertParentSql = "INSERT INTO public.menu_item (menu_code, menu_name, menu_price, category) VALUES (?, ?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtParent = conn.prepareStatement(insertParentSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmtParent.setInt(1, item.getMenuCode());
                pstmtParent.setString(2, item.getMenuName());
                pstmtParent.setInt(3, item.getMenuPrice());
                pstmtParent.setString(4, item.getCategory());

                int affectedRows = pstmtParent.executeUpdate();
                if (affectedRows == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet generatedKeys = pstmtParent.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int newId = generatedKeys.getInt(1);
                        item.setId(newId);

                        if (item instanceof Food) {
                            String insertFoodSql = "INSERT INTO public.food (food_id, portion) VALUES (?, ?)";
                            try (PreparedStatement pstmtFood = conn.prepareStatement(insertFoodSql)) {
                                pstmtFood.setInt(1, newId);
                                pstmtFood.setString(2, ((Food) item).getPortion());
                                pstmtFood.executeUpdate();
                            }
                        } else if (item instanceof Drink) {
                            String insertDrinkSql = "INSERT INTO public.drink (drink_id, temperature) VALUES (?, ?)";
                            try (PreparedStatement pstmtDrink = conn.prepareStatement(insertDrinkSql)) {
                                pstmtDrink.setInt(1, newId);
                                pstmtDrink.setString(2, ((Drink) item).getTemperature());
                                pstmtDrink.executeUpdate();
                            }
                        }
                    } else {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    // ngubah data menu yang udah ada di database berdasarkan primary key id-nya.
    // sama kayak insertmenu, prosesnya dibungkus transaksi manual biar update di tabel parent dan child sinkron
    // 1. update kolom menu_code, menu_name, dan menu_price di tabel induk public.menu_item
    // 2. cek instanceof food atau drink, lalu downcast objeknya buat update kolom portion di tabel food
    //    atau kolom temperature di tabel drink sesuai id menu yang diedit
    // 3. commit transaksi kalau sukses, atau rollback kalau ada error di tengah jalan
    public boolean updateMenu(MenuItem item) throws SQLException {
        String updateParentSql = "UPDATE public.menu_item SET menu_code = ?, menu_name = ?, menu_price = ? WHERE id = ?";

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtParent = conn.prepareStatement(updateParentSql)) {
                pstmtParent.setInt(1, item.getMenuCode());
                pstmtParent.setString(2, item.getMenuName());
                pstmtParent.setInt(3, item.getMenuPrice());
                pstmtParent.setInt(4, item.getId());

                int affectedRows = pstmtParent.executeUpdate();
                if (affectedRows == 0) {
                    conn.rollback();
                    return false;
                }

                if (item instanceof Food) {
                    String updateFoodSql = "UPDATE public.food SET portion = ? WHERE food_id = ?";
                    try (PreparedStatement pstmtFood = conn.prepareStatement(updateFoodSql)) {
                        pstmtFood.setString(1, ((Food) item).getPortion());
                        pstmtFood.setInt(2, item.getId());
                        pstmtFood.executeUpdate();
                    }
                } else if (item instanceof Drink) {
                    String updateDrinkSql = "UPDATE public.drink SET temperature = ? WHERE drink_id = ?";
                    try (PreparedStatement pstmtDrink = conn.prepareStatement(updateDrinkSql)) {
                        pstmtDrink.setString(1, ((Drink) item).getTemperature());
                        pstmtDrink.setInt(2, item.getId());
                        pstmtDrink.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    // ngehapus satu record menu dari tabel induk public.menu_item berdasarkan id-nya.
    // karena foreign key di tabel food dan drink udah diset on delete cascade di postgresql,
    // baris pasangannya di tabel anak bakal otomatis ikut kehapus sendiri. balikin true kalau ada baris yang kehapus
    public boolean deleteMenu(int id) throws SQLException {
        String deleteSql = "DELETE FROM public.menu_item WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }
}