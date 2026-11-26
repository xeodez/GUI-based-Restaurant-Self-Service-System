package main.java.model;

// abstract parent class buat semua item menu di aplikasi, gak bisa dibikin objeknya langsung
// harus lewat subclass kayak food atau drink karena tiap jenis menu ada yang atributnya beda
public abstract class MenuItem {

    private int id;
    private int menuCode;
    private String menuName;
    private int menuPrice;

    // konstruktor utama buat ngisi semua atribut menu sekaligus termasuk id dari database.
    // dipake pas narik data menu yang udah kesimpen di tabel postgresql lewat dao
    public MenuItem(int id, int mc, String mn, int mp) {
        this.id = id;
        this.menuCode = mc;
        this.menuName = mn;
        this.menuPrice = mp;
    }

    // konstruktor tanpa id
    // kepake pas admin baru nambahin menu baru di form ui sebelum dapet auto-increment id dari database
    public MenuItem(int mc, String mn, int mp) {
        this(0, mc, mn, mp);
    }

    // konstruktor default
    public MenuItem() {
    }

    // ngambil nilai id primary key menu dari database
    public int getId() {
        return id;
    }

    // ngubah atau ngisi nilai id menu
    public void setId(int id) {
        this.id = id;
    }

    // ngeset kode unik menu
    public void setMenuCode(int menuCode) {
        this.menuCode = menuCode;
    }

    // ngambil kode unik menu buat ditampilin di tabel atau dicari pas user milih pesanan
    public int getMenuCode() {
        return menuCode;
    }

    // ngubah nama menu yang disimpen di objek
    public void setMenuName(String menuName) {
        this.menuName = menuName;
    }

    // ngambil nama menu buat ditampilin di katalog, keranjang, sama struk
    public String getMenuName() {
        return menuName;
    }

    // ngubah harga satuan menu 
    public void setMenuPrice(int menuPrice) {
        this.menuPrice = menuPrice;
    }

    // ngambil harga satuan menu sebelum kena pajak
    public int getMenuPrice() {
        return menuPrice;
    }

    @Override
    public String toString() {
        return String.format("M%d - %s (Rp %d)", menuCode, menuName, menuPrice);
    }

    // abstract buat ngitung pajak per item, wajib dioverride di child class karena persen pajak food & drink beda
    public abstract int calculateTax();

    // abstract buat ngecek apakah data menu udah valid sebelum disimpen atau diupdate ke database
    public abstract boolean validate();

    // abstract buat balikin nama kategori menu food atau drink 
    public abstract String getCategory();

    // abstract buat ngambil info tambahan spesifik masing-masing turunan (porsi buat makanan, suhu buat minuman)
    public abstract String getDetailInfo();
}