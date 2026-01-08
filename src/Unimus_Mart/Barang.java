package Unimus_Mart;

import javafx.beans.property.*;

public class Barang {
    private IntegerProperty idBarang;
    private StringProperty namaBarang;
    private DoubleProperty harga;
    private IntegerProperty stok;

    public Barang(int id, String nama, double harga, int stok) {
        this.idBarang = new SimpleIntegerProperty(id);
        this.namaBarang = new SimpleStringProperty(nama);
        this.harga = new SimpleDoubleProperty(harga);
        this.stok = new SimpleIntegerProperty(stok);
    }

    // Getters & Property Methods (Wajib untuk TableView)
    public int getIdBarang() { return idBarang.get(); }
    public IntegerProperty idBarangProperty() { return idBarang; }

    public String getNamaBarang() { return namaBarang.get(); }
    public StringProperty namaBarangProperty() { return namaBarang; }

    public double getHarga() { return harga.get(); }
    public DoubleProperty hargaProperty() { return harga; }

    public int getStok() { return stok.get(); }
    public IntegerProperty stokProperty() { return stok; }

    // Override toString agar nanti pas masuk ComboBox (di Transaksi), 
    // yang muncul bukan alamat memori, tapi Namanya.
    @Override
    public String toString() {
        return getNamaBarang(); 
    }
}