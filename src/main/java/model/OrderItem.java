package main.java.model;

// class penghubung antara satu objek menuitem dengan jumlah porsi (quantity) yang dipesan di keranjang
public class OrderItem {

    private MenuItem item;
    private int quantity;

    // konstruktor buat bungkus satu menu beserta jumlah belinya jadi satu baris item pesanan
    public OrderItem(MenuItem i, int q) {
        this.item = i;
        this.quantity = q;
    }

    // ngambil besaran pajak untuk 1 satuan item dengan manggil method calculatetax() milik item-nya
    public int getItemTax() {
        return item.calculateTax();
    }

    // ngitung total harga bersih per baris pesanan (harga satuan + pajak satuan) dikali jumlah beli
    public int getSubtotal() {
        return (item.getMenuPrice() + item.calculateTax()) * quantity;
    }

    // ngambil objek asli menuitem (bisa food atau drink) yang ada di dalam baris pesanan ini
    public MenuItem getItem() {
        return item;
    }

    // getter jembatan buat ngambil kode menu langsung dari objek item
    public int getMenuCode() {
        return item.getMenuCode();
    }

    // getter jembatan buat ngambil nama menu langsung
    public String getMenuName() {
        return item.getMenuName();
    }

    // getter alternatif buat ngambil kode menu pas ngerender baris tabel di struk html
    public int getOrderMenuCode() {
        return item.getMenuCode();
    }

    // getter alternatif buat ngambil nama menu pas ngerender struk html
    public String getOrderMenuName() {
        return item.getMenuName();
    }

    // ngambil info detail spesifik item (porsi makanan atau suhu minuman)
    public String getOrderDetailInfo() {
        return item.getDetailInfo();
    }

    // ngambil harga satuan asli menu sebelum pajak buat ditampilin di kolom harga struk
    public int getOrderMenuPrice() {
        return item.getMenuPrice();
    }

    // ngubah jumlah pembelian item ini kalau user nambah atau ngurangin qty di keranjang
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // ngambil jumlah item yang dipesan
    public int getQuantity() {
        return quantity;
    }
}