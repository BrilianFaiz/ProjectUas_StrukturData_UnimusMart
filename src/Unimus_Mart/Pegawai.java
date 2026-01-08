package Unimus_Mart;

import javafx.beans.property.*;

public class Pegawai {
    private IntegerProperty idPegawai;
    private StringProperty nama;
    private StringProperty shift;
    private StringProperty jabatan;

    public Pegawai(int id, String nama, String shift, String jabatan) {
        this.idPegawai = new SimpleIntegerProperty(id);
        this.nama = new SimpleStringProperty(nama);
        this.shift = new SimpleStringProperty(shift);
        this.jabatan = new SimpleStringProperty(jabatan);
    }

    // Getters & Property
    public int getIdPegawai() { return idPegawai.get(); }
    public IntegerProperty idPegawaiProperty() { return idPegawai; }

    public String getNama() { return nama.get(); }
    public StringProperty namaProperty() { return nama; }

    public String getShift() { return shift.get(); }
    public StringProperty shiftProperty() { return shift; }

    public String getJabatan() { return jabatan.get(); }
    public StringProperty jabatanProperty() { return jabatan; }

    // PENTING: Supaya nanti di ComboBox Transaksi yang muncul Namanya
    @Override
    public String toString() {
        return getNama(); 
    }
}