package Unimus_Mart;

import java.sql.Date;
import javafx.beans.property.*;

public class LaporanPenjualan {
    // Kita pakai ObjectProperty untuk Tanggal biar mudah diformat
    private ObjectProperty<Date> tanggal;
    private StringProperty namaPegawai;
    private StringProperty namaCustomer;
    private StringProperty namaBarang;
    private IntegerProperty jumlah;
    private DoubleProperty subtotal;

    public LaporanPenjualan(Date tanggal, String namaPegawai, String namaCustomer, String namaBarang, int jumlah, double subtotal) {
        this.tanggal = new SimpleObjectProperty<>(tanggal);
        this.namaPegawai = new SimpleStringProperty(namaPegawai);
        this.namaCustomer = new SimpleStringProperty(namaCustomer);
        this.namaBarang = new SimpleStringProperty(namaBarang);
        this.jumlah = new SimpleIntegerProperty(jumlah);
        this.subtotal = new SimpleDoubleProperty(subtotal);
    }

    // --- GETTERS & PROPERTY ---
    public ObjectProperty<Date> tanggalProperty() { return tanggal; }
    public StringProperty namaPegawaiProperty() { return namaPegawai; }
    public StringProperty namaCustomerProperty() { return namaCustomer; }
    public StringProperty namaBarangProperty() { return namaBarang; }
    public IntegerProperty jumlahProperty() { return jumlah; }
    public DoubleProperty subtotalProperty() { return subtotal; }
}