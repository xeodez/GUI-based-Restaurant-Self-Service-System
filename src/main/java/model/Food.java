package main.java.model;

// subclass turunan dari menuitem khusus buat item makanan, nambahin atribut spesifik berupa porsi
public class Food extends MenuItem {

    private String portion;

    // konstruktor lengkap buat bikin objek food dari data database (udah punya id)
    // ngoper id, kode, nama, dan harga ke konstruktor parent menuitem, sisanya nyimpen porsi
    public Food(int id, int fc, String fn, int fp, String portion) {
        super(id, fc, fn, fp);
        this.portion = portion;
    }

    // konstruktor buat bikin objek food baru dari inputan user (belum punya id)
    public Food(int fc, String fn, int fp, String portion) {
        super(fc, fn, fp);
        this.portion = portion;
    }

    // ngubah ukuran atau keterangan porsi makanan (misal "regular" atau "large")
    public void setPortion(String portion) {
        this.portion = portion;
    }

    // ngambil nilai mentah atribut portion buat disimpen ke db atau ditampilin pas edit form
    public String getPortion() {
        return portion;
    }

    // ngambil keterangan porsi yang udah diformat
    // kalau atribut portion kebetulan null, otomatis dikasih default "regular" biar gak muncul tulisan null
    public String getPortionInfo() {
        return "Porsi: " + (portion != null ? portion : "Regular");
    }

    // pajak khusus makanan kena pajak 20% dari harga dasar menu
    @Override
    public int calculateTax() {
        return (int) (getMenuPrice() * 0.20);
    }

    // ngevalidasi semua field makanan sebelum masuk ke database
    // kode menu dan harga harus lebih dari 0, nama menu gak boleh kosong/spasi doang, dan porsi wajib diisi
    @Override
    public boolean validate() {
        return getMenuCode() > 0
                && getMenuName() != null && !getMenuName().trim().isEmpty()
                && getMenuPrice() > 0
                && portion != null && !portion.trim().isEmpty();
    }

    // ngasih tau kalau objek ini masuk kategori food
    @Override
    public String getCategory() {
        return "Food";
    }

    // ngeoverride getdetailinfo dari parent dengan manggil getportioninfo(),
    // jadi pas dipanggil di keranjang atau struk langsung keluar info porsinya
    @Override
    public String getDetailInfo() {
        return getPortionInfo();
    }
}