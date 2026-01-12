package Unimus_Mart;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {

	@Override
	public void start(Stage primaryStage) {
		BorderPane root = new BorderPane();

		MenuBar menuBar = new MenuBar();
		// Di dalam method start() Main.java
		Menu menuData = new Menu("Data Master");
		MenuItem miBarang = new MenuItem("Barang");
		MenuItem miPegawai = new MenuItem("Pegawai"); // Tambah ini
		MenuItem miCustomer = new MenuItem("Customermd"); // Tambah ini
		MenuItem miTransaksi = new MenuItem("Transaksi Kasir");

		Menu menuLaporan = new Menu("Laporan"); // Menu Baru
		MenuItem miLaporanJual = new MenuItem("Riwayat Penjualan");

		miLaporanJual.setOnAction(e -> LaporanPenjualanView.show());
		miBarang.setOnAction(e -> BarangCRUD.show());
		miPegawai.setOnAction(e -> PegawaiCRUD.show()); // Aktifkan ini
		miCustomer.setOnAction(e -> CustomerCRUD.show()); // Aktifkan ini
		miTransaksi.setOnAction(e -> TransaksiCRUD.show());
		menuData.getItems().add(miTransaksi);
		menuData.getItems().addAll(miBarang, miPegawai, miCustomer);
		menuBar.getMenus().add(menuData);
		menuLaporan.getItems().add(miLaporanJual);
		menuBar.getMenus().add(menuLaporan);
		root.setTop(menuBar);

		// Menambahkan gambar Sbg Latar belakang
		Image image = new Image(getClass().getResourceAsStream("/Img/unimus mart.jpg"));
		BackgroundImage backgroudImage = new BackgroundImage(image, BackgroundRepeat.NO_REPEAT,
				BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
				new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true));
		root.setBackground(new Background(backgroudImage));

		Scene scene = new Scene(root, 800, 600);
		primaryStage.setTitle("Sistem Informasi Unimus Mart");
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}