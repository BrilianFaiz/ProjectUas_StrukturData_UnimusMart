package Unimus_Mart;

import java.sql.*;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class TransaksiCRUD {

    // List sementara buat nampung barang yang mau dibeli (Keranjang Belanja)
    private static ObservableList<Keranjang> listKeranjang = FXCollections.observableArrayList();
    private static TableView<Keranjang> tableKeranjang = new TableView<>();
    private static Label lblTotalBayar = new Label("Total: Rp 0");

    public static void show() {
        Stage stage = new Stage();
        stage.setTitle("Kasir / Transaksi Baru");
        
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        // --- BAGIAN 1: HEADER (Siapa yang beli & Siapa yang melayani) ---
        GridPane gridHeader = new GridPane();
        gridHeader.setHgap(10); gridHeader.setVgap(10);

        ComboBox<Pegawai> cmbPegawai = new ComboBox<>();
        ComboBox<Customer> cmbCustomer = new ComboBox<>();
        DatePicker pickTanggal = new DatePicker(LocalDate.now());

        // Load data ComboBox
        loadComboData(cmbPegawai, cmbCustomer);

        gridHeader.addRow(0, new Label("Kasir/Pegawai:"), cmbPegawai);
        gridHeader.addRow(1, new Label("Customer:"), cmbCustomer);
        gridHeader.addRow(2, new Label("Tanggal:"), pickTanggal);

        // --- BAGIAN 2: PILIH BARANG (Input Barang) ---
        HBox boxBarang = new HBox(10);
        ComboBox<Barang> cmbBarang = new ComboBox<>();
        TextField txtJumlah = new TextField("1");
        Button btnTambah = new Button("+ Masukkan Keranjang");
        
        loadBarangData(cmbBarang); // Load data barang

        boxBarang.getChildren().addAll(new Label("Pilih Barang:"), cmbBarang, new Label("Jml:"), txtJumlah, btnTambah);

        // --- LOGIKA TAMBAH KE KERANJANG (Cuma Tampil di Layar, Belum ke DB) ---
        btnTambah.setOnAction(e -> {
            if (cmbBarang.getValue() != null) {
                int qty = Integer.parseInt(txtJumlah.getText());
                Barang b = cmbBarang.getValue();
                
                // Cek stok dulu, cukup gak?
                if (qty > b.getStok()) {
                    showAlert("Stok kurang! Sisa: " + b.getStok());
                    return;
                }

                // Masukkan ke tabel sementara
                listKeranjang.add(new Keranjang(b, qty));
                hitungTotal(); // Update label total harga
            }
        });

        // --- BAGIAN 3: TABEL KERANJANG ---
        setupTabelKeranjang();

        // --- BAGIAN 4: TOMBOL CHECKOUT (SIMPAN PERMANEN & POTONG STOK) ---
        Button btnCheckout = new Button("SIMPAN TRANSAKSI & POTONG STOK");
        btnCheckout.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        btnCheckout.setOnAction(e -> {
            simpanTransaksi(cmbPegawai.getValue(), cmbCustomer.getValue(), pickTanggal.getValue());
            stage.close();
        });

        root.getChildren().addAll(
            new Label("--- INPUT TRANSAKSI ---"), gridHeader, 
            new Separator(),
            boxBarang, 
            tableKeranjang, lblTotalBayar, 
            btnCheckout
        );

        Scene scene = new Scene(root, 700, 550);
        stage.setScene(scene);
        stage.show();
    }

    // --- LOGIKA UTAMA: SIMPAN KE DATABASE & UPDATE STOK ---
    private static void simpanTransaksi(Pegawai pegawai, Customer customer, LocalDate tanggal) {
        if (pegawai == null || customer == null || listKeranjang.isEmpty()) {
            showAlert("Data Transaksi belum lengkap / Keranjang kosong!");
            return;
        }

        Connection conn = null;
        try {
            conn = DBconnection.getConnection();
            // Matikan auto-commit biar aman (Transaksi Atomik)
            // Artinya: Kalau update stok gagal, simpan transaksi juga dibatalkan.
            conn.setAutoCommit(false); 

            // 1. INSERT HEADER (Tabel Transaksi)
            String sqlHeader = "INSERT INTO transaksi (id_pegawai, id_customer, tanggal) VALUES (?, ?, ?)";
            // RETURN_GENERATED_KEYS penting buat dapetin ID Transaksi yang baru aja dibuat
            PreparedStatement stmtHeader = conn.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS);
            stmtHeader.setInt(1, pegawai.getIdPegawai());
            stmtHeader.setInt(2, customer.getIdCustomer());
            stmtHeader.setDate(3, java.sql.Date.valueOf(tanggal));
            stmtHeader.executeUpdate();

            // Ambil ID Transaksi yang baru jadi
            ResultSet rsId = stmtHeader.getGeneratedKeys();
            int idTransaksiBaru = 0;
            if (rsId.next()) {
                idTransaksiBaru = rsId.getInt(1);
            }

            // 2. INSERT DETAIL & UPDATE STOK (Looping isi keranjang)
            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, subtotal) VALUES (?, ?, ?, ?)";
            String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ?"; // <--- INI PENGURANGAN STOK

            PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement stmtStok = conn.prepareStatement(sqlUpdateStok);

            for (Keranjang item : listKeranjang) {
                // A. Simpan Detail
                stmtDetail.setInt(1, idTransaksiBaru);
                stmtDetail.setInt(2, item.getBarang().getIdBarang());
                stmtDetail.setInt(3, item.getJumlah());
                stmtDetail.setDouble(4, item.getSubtotal());
                stmtDetail.addBatch(); // Kumpulin dulu

                // B. Kurangi Stok Barang
                stmtStok.setInt(1, item.getJumlah()); // Kurangi stok sebesar jumlah beli
                stmtStok.setInt(2, item.getBarang().getIdBarang());
                stmtStok.addBatch(); // Kumpulin dulu
            }

            // Jalankan semua perintah
            stmtDetail.executeBatch();
            stmtStok.executeBatch();

            // Kalau semua lancar, simpan permanen
            conn.commit();
            showAlert("Transaksi Berhasil! Stok barang sudah berkurang.");
            listKeranjang.clear();

        } catch (SQLException ex) {
            try { if (conn != null) conn.rollback(); } catch (SQLException e) {} // Batalkan jika error
            ex.printStackTrace();
            showAlert("Gagal menyimpan transaksi: " + ex.getMessage());
        }
    }

    // --- Helper Methods ---

    private static void setupTabelKeranjang() {
        TableColumn<Keranjang, String> colBarang = new TableColumn<>("Barang");
        colBarang.setCellValueFactory(d -> d.getValue().getBarang().namaBarangProperty());

        TableColumn<Keranjang, Integer> colJml = new TableColumn<>("Qty");
        colJml.setCellValueFactory(d -> d.getValue().jumlahProperty().asObject());

        TableColumn<Keranjang, Double> colSub = new TableColumn<>("Subtotal");
        colSub.setCellValueFactory(d -> d.getValue().subtotalProperty().asObject());

        tableKeranjang.getColumns().addAll(colBarang, colJml, colSub);
        tableKeranjang.setItems(listKeranjang);
    }

    private static void hitungTotal() {
        double total = 0;
        for (Keranjang k : listKeranjang) {
            total += k.getSubtotal();
        }
        lblTotalBayar.setText("Total Bayar: Rp " + total);
    }
    
    private static void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).show();
    }

    // Load data Customer & Pegawai ke ComboBox
    private static void loadComboData(ComboBox<Pegawai> cmbP, ComboBox<Customer> cmbC) {
        try (Connection conn = DBconnection.getConnection()) {
            // Pegawai
            ResultSet rsP = conn.createStatement().executeQuery("SELECT * FROM pegawai");
            while(rsP.next()) cmbP.getItems().add(new Pegawai(rsP.getInt("id_pegawai"), rsP.getString("nama"), rsP.getString("shift"), rsP.getString("jabatan")));
            
            // Customer
            ResultSet rsC = conn.createStatement().executeQuery("SELECT * FROM customer");
            while(rsC.next()) cmbC.getItems().add(new Customer(rsC.getInt("id_customer"), rsC.getString("nama_customer")));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Load Barang ke ComboBox
    private static void loadBarangData(ComboBox<Barang> cmbB) {
        try (Connection conn = DBconnection.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM barang");
            while(rs.next()) cmbB.getItems().add(new Barang(rs.getInt("id_barang"), rs.getString("nama_barang"), rs.getDouble("harga"), rs.getInt("stok")));
        } catch (Exception e) { e.printStackTrace(); }
    }
}