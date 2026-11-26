package main.java.model;

// class model buat nyimpen data pembeli yang lagi mesen di uinya
public class Customer {

    private int id;
    private String name;
    private String phoneNumber;

    // konstruktor lengkap buat bikin objek customer beserta id dari database (dipake pas load data dari db)
    public Customer(int id, String n, String pn) {
        this.id = id;
        this.name = n;
        this.phoneNumber = pn;
    }

    // konstruktor buat customer baru yang baru input nama & no hp pas checkout,
    // id diset default 0 dulu sebelum dapet id asli dari hasil insert ke database
    public Customer(String n, String pn) {
        this(0, n, pn);
    }

    // ngambil id primary key customer
    public int getId() {
        return id;
    }

    // nge-set id customer abis berhasil disimpen ke tabel customer di postgresql
    public void setId(int id) {
        this.id = id;
    }

    // ngubah nama customer
    public void setName(String name) {
        this.name = name;
    }

    // ngambil nama customer buat ditampilin di ringkasan order maupun struk html
    public String getName() {
        return name;
    }

    // ngubah nomor telepon customer
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // ngambil nomor telepon customer
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // validasi input data customer sebelum checkout diproses:
    // nama wajib diisi (bukan spasi doang), nomor hp harus full angka semua, dan panjangnya antara 8 sampai 15 digit
    public boolean validate() {
        return name != null && !name.trim().isEmpty()
                && phoneNumber != null && phoneNumber.matches("\\d+")
                && phoneNumber.length() >= 8 && phoneNumber.length() <= 15;
    }

    // format teks default kalau objek customer langsung dicetak ke string
    @Override
    public String toString() {
        return name + " (" + phoneNumber + ")";
    }
}