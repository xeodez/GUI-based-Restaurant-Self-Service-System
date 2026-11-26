package main.java.model;

// subclass turunan dari menuitem khusus buat minuman, punya atribut tambahan suhu penyajian
public class Drink extends MenuItem {

    private String temperature;

    // konstruktor lengkap buat bikin objek drink pas ngambil data dari database yang udah ada id-nya.
    // atribut umum dilempar ke parent menuitem, atribut temperature disimpen di class ini
    public Drink(int id, int dc, String dn, int dp, String temperature) {
        super(id, dc, dn, dp);
        this.temperature = temperature;
    }

    // konstruktor buat bikin objek drink baru pas admin input menu baru
    public Drink(int dc, String dn, int dp, String temperature) {
        super(dc, dn, dp);
        this.temperature = temperature;
    }

    // ngubah suhu penyajian minuman ("cold" atau "hot")
    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    // ngambil nilai mentah suhu minuman buat kebutuhan query database atau ngisi ulang form pas mode edit
    public String getTemperature() {
        return temperature;
    }

    // ngerakit teks keterangan penyajian yang siap tampil di ui/struk.
    // kalau temperature masih null, fallback otomatis ke cold biar tampilannya tetep aman
    public String getServingTemperature() {
        return "Penyajian: " + (temperature != null ? temperature : "Cold");
    }

    // implementasi aturan pajak khusus minuman 10% dari harga menu
    @Override
    public int calculateTax() {
        return (int) (getMenuPrice() * 0.10);
    }

    // ngecek kelayakan data minuman sebelum disimpen
    // kode & harga harus positif, nama gak boleh kosong, dan suhu wajib diisi "cold" atau "hot"
    @Override
    public boolean validate() {
        return getMenuCode() > 0
                && getMenuName() != null && !getMenuName().trim().isEmpty()
                && getMenuPrice() > 0
                && temperature != null
                && (temperature.equalsIgnoreCase("Cold") || temperature.equalsIgnoreCase("Hot"));
    }

    // penanda identitas kalau item menu ini adalah drink
    @Override
    public String getCategory() {
        return "Drink";
    }

    // ngeoverride method abstrak dari parent supaya saat diakses lewat referensi menuitem
    // langsung balikin info suhu penyajian minuman
    @Override
    public String getDetailInfo() {
        return getServingTemperature();
    }
}