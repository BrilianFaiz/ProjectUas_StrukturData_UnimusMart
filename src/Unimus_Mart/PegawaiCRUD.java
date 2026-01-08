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

public class PegawaiCRUD {

    private static TableView<Pegawai> table = new TableView<>();
    private static ObservableList<Pegawai> listPegawai = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // 1. Setup Tabel
        TableColumn<Pegawai, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> data.getValue().idPegawaiProperty().asObject());

        TableColumn<Pegawai, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<Pegawai, String> colShift = new TableColumn<>("Shift");
        colShift.setCellValueFactory(data -> data.getValue().shiftProperty());

        TableColumn<Pegawai, String> colJabatan = new TableColumn<>("Jabatan");
        colJabatan.setCellValueFactory(data -> data.getValue().jabatanProperty());

        table.getColumns().addAll(colId, colNama, colShift, colJabatan);
        table.setItems(listPegawai);

        // 2. Tombol Aksi
        Button btnAdd = new Button("Tambah Pegawai");
        Button btnEdit = new Button("Edit");
        Button btnDel = new Button("Hapus");
        HBox buttonBox = new HBox(10, btnAdd, btnEdit, btnDel);

        btnAdd.setOnAction(e -> showForm(null));
        btnEdit.setOnAction(e -> {
            Pegawai selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) showForm(selected);
        });
        btnDel.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, buttonBox);
        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Kelola Data Pegawai");
        stage.show();
        
        loadData();
    }

    private static void loadData() {
        listPegawai.clear();
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM pegawai")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                listPegawai.add(new Pegawai(
                    rs.getInt("id_pegawai"),
                    rs.getString("nama"),
                    rs.getString("shift"),
                    rs.getString("jabatan")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void showForm(Pegawai p) {
        Stage stage = new Stage();
        stage.setTitle(p == null ? "Tambah Pegawai" : "Edit Pegawai");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));

        TextField txtNama = new TextField();
        
        // Pakai ComboBox biar inputnya standar
        ComboBox<String> cmbShift = new ComboBox<>();
        cmbShift.getItems().addAll("Pagi", "Siang", "Malam");
        
        ComboBox<String> cmbJabatan = new ComboBox<>();
        cmbJabatan.getItems().addAll("Kasir", "Admin", "Manager");

        if (p != null) {
            txtNama.setText(p.getNama());
            cmbShift.setValue(p.getShift());
            cmbJabatan.setValue(p.getJabatan());
        }

        grid.addRow(0, new Label("Nama:"), txtNama);
        grid.addRow(1, new Label("Shift:"), cmbShift);
        grid.addRow(2, new Label("Jabatan:"), cmbJabatan);

        Button btnSimpan = new Button("Simpan");
        btnSimpan.setOnAction(e -> {
            try (Connection conn = DBconnection.getConnection()) {
                String sql;
                PreparedStatement stmt;
                
                if (p == null) {
                    sql = "INSERT INTO pegawai (nama, shift, jabatan) VALUES (?, ?, ?)";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                    stmt.setString(2, cmbShift.getValue());
                    stmt.setString(3, cmbJabatan.getValue());
                } else {
                    sql = "UPDATE pegawai SET nama=?, shift=?, jabatan=? WHERE id_pegawai=?";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                    stmt.setString(2, cmbShift.getValue());
                    stmt.setString(3, cmbJabatan.getValue());
                    stmt.setInt(4, p.getIdPegawai());
                }
                stmt.executeUpdate();
                loadData();
                stage.close();
            } catch (SQLException ex) { ex.printStackTrace(); }
        });

        VBox layout = new VBox(10, grid, btnSimpan);
        layout.setPadding(new Insets(10));
        stage.setScene(new Scene(layout));
        stage.show();
    }

    private static void deleteData() {
        Pegawai selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try (Connection conn = DBconnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM pegawai WHERE id_pegawai=?")) {
                stmt.setInt(1, selected.getIdPegawai());
                stmt.executeUpdate();
                loadData();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}