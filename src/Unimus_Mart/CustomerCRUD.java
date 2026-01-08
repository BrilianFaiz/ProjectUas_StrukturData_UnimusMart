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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerCRUD {

    private static TableView<Customer> table = new TableView<>();
    private static ObservableList<Customer> listCustomer = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        TableColumn<Customer, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> data.getValue().idCustomerProperty().asObject());

        TableColumn<Customer, String> colNama = new TableColumn<>("Nama Customer");
        colNama.setCellValueFactory(data -> data.getValue().namaCustomerProperty());

        table.getColumns().addAll(colId, colNama);
        table.setItems(listCustomer);

        Button btnAdd = new Button("Tambah");
        Button btnEdit = new Button("Edit");
        Button btnDel = new Button("Hapus");
        HBox hb = new HBox(10, btnAdd, btnEdit, btnDel);

        btnAdd.setOnAction(e -> showForm(null));
        btnEdit.setOnAction(e -> {
            Customer c = table.getSelectionModel().getSelectedItem();
            if (c != null) showForm(c);
        });
        btnDel.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, hb);
        Scene scene = new Scene(root, 400, 400);
        stage.setScene(scene);
        stage.setTitle("Data Customer");
        stage.show();
        
        loadData();
    }

    private static void loadData() {
        listCustomer.clear();
        try (Connection conn = DBconnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM customer")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                // Sesuai PDF [cite: 55-56]: id_customer, nama_customer
                listCustomer.add(new Customer(
                    rs.getInt("id_customer"),
                    rs.getString("nama_customer")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void showForm(Customer c) {
        Stage stage = new Stage();
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        TextField txtNama = new TextField();
        if (c != null) txtNama.setText(c.getNamaCustomer());

        Button btnSave = new Button("Simpan");
        btnSave.setOnAction(e -> {
            try (Connection conn = DBconnection.getConnection()) {
                String sql;
                PreparedStatement stmt;
                if (c == null) {
                    sql = "INSERT INTO customer (nama_customer) VALUES (?)";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                } else {
                    sql = "UPDATE customer SET nama_customer=? WHERE id_customer=?";
                    stmt = conn.prepareStatement(sql);
                    stmt.setString(1, txtNama.getText());
                    stmt.setInt(2, c.getIdCustomer());
                }
                stmt.executeUpdate();
                loadData();
                stage.close();
            } catch (SQLException ex) { ex.printStackTrace(); }
        });

        box.getChildren().addAll(new Label("Nama Customer:"), txtNama, btnSave);
        stage.setScene(new Scene(box));
        stage.show();
    }

    private static void deleteData() {
        Customer c = table.getSelectionModel().getSelectedItem();
        if (c != null) {
            try (Connection conn = DBconnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM customer WHERE id_customer=?")) {
                stmt.setInt(1, c.getIdCustomer());
                stmt.executeUpdate();
                loadData();
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}