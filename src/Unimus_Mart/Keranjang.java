package Unimus_Mart;

import javafx.beans.property.*;

public class Keranjang {
    // Class ini cuma buat nampung data sementara di Tabel Keranjang
    private Barang barang;
    private IntegerProperty jumlah;
    private DoubleProperty subtotal;

    public Keranjang(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = new SimpleIntegerProperty(jumlah);
        this.subtotal = new SimpleDoubleProperty(barang.getHarga() * jumlah);
    }

    public Barang getBarang() { return barang; }
    
    public int getJumlah() { return jumlah.get(); }
    public IntegerProperty jumlahProperty() { return jumlah; }

    public double getSubtotal() { return subtotal.get(); }
    public DoubleProperty subtotalProperty() { return subtotal; }
}