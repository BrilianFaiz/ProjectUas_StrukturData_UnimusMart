package Unimus_Mart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.sql.Date;   // <--- Ganti jadi ini biar sama dengan Model
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LaporanPenjualanView {

    private static TableView<LaporanPenjualan> table = new TableView<>();
    private static ObservableList<LaporanPenjualan> listLaporan = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        stage.setTitle("Laporan Riwayat Penjualan");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // --- 1. SETUP KOLOM TABEL ---
        table = new TableView<>();

        // Kolom Tanggal (dengan format biar rapi)
        TableColumn<LaporanPenjualan, Date> colTanggal = new TableColumn<>("Waktu Transaksi");
        colTanggal.setCellValueFactory(data -> data.getValue().tanggalProperty());
        colTanggal.setCellFactory(column -> new TableCell<LaporanPenjualan, Date>() {
            private SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy"); // Bisa tambah HH:mm jika tipe data DB datetime
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(format.format(item));
            }
        });

        // Kolom Pegawai
        TableColumn<LaporanPenjualan, String> colPegawai = new TableColumn<>("Pegawai");
        colPegawai.setCellValueFactory(data -> data.getValue().namaPegawaiProperty());

        // Kolom Customer
        TableColumn<LaporanPenjualan, String> colCustomer = new TableColumn<>("Customer");
        colCustomer.setCellValueFactory(data -> data.getValue().namaCustomerProperty());

        // Kolom Barang
        TableColumn<LaporanPenjualan, String> colBarang = new TableColumn<>("Barang Dibeli");
        colBarang.setCellValueFactory(data -> data.getValue().namaBarangProperty());

        // Kolom Jumlah
        TableColumn<LaporanPenjualan, Integer> colJumlah = new TableColumn<>("Qty");
        colJumlah.setCellValueFactory(data -> data.getValue().jumlahProperty().asObject());

        // Kolom Subtotal
        TableColumn<LaporanPenjualan, Double> colTotal = new TableColumn<>("Subtotal");
        colTotal.setCellValueFactory(data -> data.getValue().subtotalProperty().asObject());

        table.getColumns().addAll(colTanggal, colPegawai, colCustomer, colBarang, colJumlah, colTotal);
        table.setItems(listLaporan);

        // Tombol Refresh
        Button btnRefresh = new Button("Refresh Data");
        btnRefresh.setOnAction(e -> loadData());

        root.getChildren().addAll(new Label("Laporan Penjualan Detail"), btnRefresh, table);
        
        Scene scene = new Scene(root, 900, 500); // Lebarkan window biar muat
        stage.setScene(scene);
        stage.show();

        loadData();
    }

    // --- LOGIKA UTAMA: QUERY JOIN 5 TABEL ---
    private static void loadData() {
        listLaporan.clear();
        
        // Query ini menggabungkan semua tabel untuk mendapatkan nama asli (bukan ID)
        String sql = "SELECT " +
                     "  t.tanggal, " +
                     "  p.nama AS nama_pegawai, " +
                     "  c.nama_customer, " +
                     "  b.nama_barang, " +
                     "  dt.jumlah, " +
                     "  dt.subtotal " +
                     "FROM detail_transaksi dt " +
                     "JOIN transaksi t ON dt.id_transaksi = t.id_transaksi " + // Sambung ke Header Transaksi
                     "JOIN barang b ON dt.id_barang = b.id_barang " +          // Sambung ke Barang
                     "JOIN pegawai p ON t.id_pegawai = p.id_pegawai " +        // Sambung ke Pegawai
                     "JOIN customer c ON t.id_customer = c.id_customer " +     // Sambung ke Customer
                     "ORDER BY t.tanggal DESC"; // Urutkan dari yang terbaru

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                listLaporan.add(new LaporanPenjualan(
                    rs.getDate("tanggal"),
                    rs.getString("nama_pegawai"),
                    rs.getString("nama_customer"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah"),
                    rs.getDouble("subtotal")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Gagal memuat laporan: " + e.getMessage()).show();
        }
    }
}