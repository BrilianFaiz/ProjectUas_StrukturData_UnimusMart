package Unimus_Mart;

import javafx.beans.property.*;

public class Customer {
    private IntegerProperty idCustomer;
    private StringProperty namaCustomer;

    public Customer(int id, String nama) {
        this.idCustomer = new SimpleIntegerProperty(id);
        this.namaCustomer = new SimpleStringProperty(nama);
    }

    public int getIdCustomer() { return idCustomer.get(); }
    public IntegerProperty idCustomerProperty() { return idCustomer; }

    public String getNamaCustomer() { return namaCustomer.get(); }
    public StringProperty namaCustomerProperty() { return namaCustomer; }

    // Override toString agar di dropdown Transaksi nanti muncul namanya
    @Override
    public String toString() {
        return getNamaCustomer();
    }
}