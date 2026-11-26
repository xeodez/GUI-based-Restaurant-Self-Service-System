package main.java.model;

// interface kontrak buat urusan cetak struk, jadi class mana pun yang implement ini
// wajib punya implementasi buat ngehasilin struk dalam bentuk file html
public interface Receipt {

    // method abstrak buat ngerender seluruh detail pesanan ke template html terus nyimpen hasilnya jadi file.
    // balikin string berupa path file html yang kebentuk, atau null kalau pas proses file ada error
    String generateReceiptHtml();
}