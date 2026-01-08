package Unimus_Mart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BarangCRUD {

    private static TableView<Barang> table = new TableView<>();
    private static ObservableList<Barang> listBarang = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // 1. SETUP KOLOM TABEL
        // Kolom ID
        TableColumn<Barang, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> data.getValue().idBarangProperty().asObject());

        // Kolom Nama
        TableColumn<Barang, String> colNama = new TableColumn<>("Nama Barang");
        colNama.setCellValueFactory(data -> data.getValue().namaBarangProperty());

        // Kolom Harga
        TableColumn<Barang, Double> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty().asObject());

        // Kolom Stok
        TableColumn<Barang, Integer> colStok = new TableColumn<>("Stok");
        colStok.setCellValueFactory(data -> data.getValue().stokProperty().asObject());

        table.getColumns().addAll(colId, colNama, colHarga, colStok);
        table.setItems(listBarang);

        // 2. TOMBOL-TOMBOL
        Button btnAdd = new Button("Tambah Barang");
        Button btnEdit = new Button("Edit");
        Button btnDel = new Button("Hapus");
        HBox buttonBox = new HBox(10, btnAdd, btnEdit, btnDel);

        // Aksi Tombol
        btnAdd.setOnAction(e -> showForm(null)); // null artinya Mode Tambah
        btnEdit.setOnAction(e -> {
            Barang selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showForm(selected); // Mode Edit
            else showAlert("Pilih barang dulu!");
        });
        btnDel.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, buttonBox);
        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Master Data Barang - Unimus Mart");
        stage.show();

        loadData();
    }

    // --- READ: Mengambil Data dari Database ---
    private static void loadData() {
        listBarang.clear();
        try (Connection conn = DBconnection.getConnection();
             // Sesuai PDF : id_barang, nama_barang, harga, stok
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM barang")) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                listBarang.add(new Barang(
                    rs.getInt("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- CREATE & UPDATE: Form Input ---
    // Saya gabung jadi satu method biar hemat kode. Kalau 'barangEdit' null berarti Tambah.
    private static void showForm(Barang barangEdit) {
        Stage stage = new Stage();
        stage.setTitle(barangEdit == null ? "Tambah Barang" : "Edit Barang");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));

        TextField txtNama = new TextField();
        TextField txtHarga = new TextField();
        TextField txtStok = new TextField();

        // Jika Edit, isi textfield dengan data lama
        if (barangEdit != null) {
            txtNama.setText(barangEdit.getNamaBarang());
            txtHarga.setText(String.valueOf(barangEdit.getHarga()));
            txtStok.setText(String.valueOf(barangEdit.getStok()));
        }

        grid.addRow(0, new Label("Nama Barang:"), txtNama);
        grid.addRow(1, new Label("Harga:"), txtHarga);
        grid.addRow(2, new Label("Stok:"), txtStok);

        Button btnSimpan = new Button("Simpan");
        btnSimpan.setOnAction(e -> {
            try (Connection conn = DBconnection.getConnection()) {
                PreparedStatement stmt;
                
                if (barangEdit == null) {
                    // MODE INSERT
                    String sql = "INSERT INTO barang (nama_barang, harga, stok) VALUES (?, ?, ?)";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                    stmt.setDouble(2, Double.parseDouble(txtHarga.getText()));
                    stmt.setInt(3, Integer.parseInt(txtStok.getText()));
                } else {
                    // MODE UPDATE
                    String sql = "UPDATE barang SET nama_barang=?, harga=?, stok=? WHERE id_barang=?";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                    stmt.setDouble(2, Double.parseDouble(txtHarga.getText()));
                    stmt.setInt(3, Integer.parseInt(txtStok.getText()));
                    stmt.setInt(4, barangEdit.getIdBarang()); // Where ID
                }
                
                stmt.executeUpdate();
                loadData();
                stage.close();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        VBox layout = new VBox(10, grid, btnSimpan);
        layout.setPadding(new Insets(10));
        stage.setScene(new Scene(layout));
        stage.show();
    }

    // --- DELETE ---
    private static void deleteData() {
        Barang selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM barang WHERE id_barang=?")) {
            stmt.setInt(1, selected.getIdBarang());
            stmt.executeUpdate();
            loadData();
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private static void showAlert(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).show();
    }
}