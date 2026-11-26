package main.java.model;

import java.util.ArrayList;

// class penampung daftar seluruh menu yang aktif di memori aplikasi 
public class MenuCatalog {

    private final ArrayList<MenuItem> menuList = new ArrayList<>();

    // konstruktor kosong buat inisialisasi katalog awal
    public MenuCatalog() {
    }

    // ngerefresh isi katalog dengan data list menu terbaru
    public void setMenuList(ArrayList<MenuItem> items) {
        menuList.clear();
        if (items != null) {
            menuList.addAll(items);
        }
    }

    // ngambil seluruh daftar menuitem (campuran objek food dan drink) yang ada di katalog
    public ArrayList<MenuItem> getMenuList() {
        return menuList;
    }

    // nyari satu item menu spesifik berdasarkan kode menunya (misal nyari kode 102).
    // ngeloop satu-satu isi menulist, kalau ketemu yang kodenya cocok langsung balikin objeknya, kalau gak ada balikin null
    public MenuItem findMenuCode(int code) {
        for (MenuItem item : menuList) {
            if (item.getMenuCode() == code) {
                return item;
            }
        }
        return null;
    }
}