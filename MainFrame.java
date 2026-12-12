import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final int KOLOM_DURASI = 4;
    private static final int KOLOM_BIAYA = 5;
    private CardLayout cardLayout;
    private JPanel panelUtama;
    private JPanel panelParkir;
    private JPanel panelRiwayat;
    private JLabel labelJam;
    private JTextField fieldPlat;
    private JComboBox<String> comboJenis;      
    private JButton tombolMasuk;
    private JTable tabelAktif;
    private DefaultTableModel modelAktif;      
    private JCheckBox checkKarcisHilang;
    private JButton tombolKeluar;
    private JButton tombolRiwayat;
    private JTable tabelRiwayat;
    private DefaultTableModel modelRiwayat;   
    private JLabel labelTotal;
    private JButton tombolKembali;
    private final ParkirDAO dao = new ParkirDAO();
    private JamThread jamThread;

    public MainFrame() {
        setTitle("ParkIn - Sistem Manajemen Parkir");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        cardLayout = new CardLayout();
        panelUtama = new JPanel(cardLayout);
        panelParkir = buatPanelParkir();
        panelRiwayat = buatPanelRiwayat();
        panelUtama.add(panelParkir, "PARKIR");
        panelUtama.add(panelRiwayat, "RIWAYAT");
        setContentPane(panelUtama);

        try {
            DatabaseHelper.getConnection().close();   
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi database gagal\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        Kendaraan.setCounter(dao.getLastId());
        muatAktif();

        jamThread = new JamThread(labelJam, this::updateDurasi);
        jamThread.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                jamThread.berhenti();
            }
        });

        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    private JPanel buatPanelParkir() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        labelJam = new JLabel("00:00:00", SwingConstants.CENTER);
        labelJam.setFont(new Font("SansSerif", Font.BOLD, 28));

        fieldPlat = new JTextField(14);
        comboJenis = new JComboBox<>(new String[] {"MOTOR", "MOBIL"});
        tombolMasuk = new JButton("Masuk");
        tombolMasuk.addActionListener(e -> masuk());
        fieldPlat.addActionListener(e -> masuk());   // tekan Enter di kolom plat

        JPanel form = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        form.setBorder(BorderFactory.createTitledBorder("Kendaraan Masuk"));
        form.add(new JLabel("Plat Nomor:"));
        form.add(fieldPlat);
        form.add(new JLabel("Jenis:"));
        form.add(comboJenis);
        form.add(tombolMasuk);

        JPanel atas = new JPanel(new BorderLayout(0, 8));
        atas.add(labelJam, BorderLayout.NORTH);
        atas.add(form, BorderLayout.CENTER);
        panel.add(atas, BorderLayout.NORTH);

        modelAktif = new DefaultTableModel(
                new String[] {"Karcis", "Plat", "Jenis", "Waktu Masuk", "Durasi", "Biaya"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelAktif = new JTable(modelAktif);
        tabelAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelAktif.setRowHeight(24);
        tabelAktif.removeColumn(tabelAktif.getColumnModel().getColumn(3));
        tabelAktif.setDefaultRenderer(LocalDateTime.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : ((LocalDateTime) value).format(FORMAT_WAKTU));
            }
        });

        JScrollPane scroll = new JScrollPane(tabelAktif);
        scroll.setBorder(BorderFactory.createTitledBorder("Kendaraan di Area Parkir"));
        panel.add(scroll, BorderLayout.CENTER);

        checkKarcisHilang = new JCheckBox("Karcis Hilang");
        tombolKeluar = new JButton("Keluar");
        tombolKeluar.addActionListener(e -> keluar());
        tombolRiwayat = new JButton("Riwayat");
        tombolRiwayat.addActionListener(e -> bukaRiwayat());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        bawah.add(checkKarcisHilang);
        bawah.add(tombolKeluar);
        bawah.add(tombolRiwayat);
        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buatPanelRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel judul = new JLabel("Riwayat Transaksi", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 22));
        panel.add(judul, BorderLayout.NORTH);

        modelRiwayat = new DefaultTableModel(
                new String[] {"Karcis", "Plat", "Jenis", "Masuk", "Keluar", "Karcis Hilang", "Biaya"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelRiwayat = new JTable(modelRiwayat);
        tabelRiwayat.setRowHeight(24);
        panel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        labelTotal = new JLabel("Total Pendapatan: Rp0");
        labelTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        tombolKembali = new JButton("Kembali");
        tombolKembali.addActionListener(e -> bukaParkir());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(labelTotal, BorderLayout.WEST);
        bawah.add(tombolKembali, BorderLayout.EAST);
        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    private void masuk() {
        String plat = fieldPlat.getText().trim().toUpperCase();
        if (plat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Plat nomor wajib diisi");
            return;
        }
        if (dao.cekPlatAktif(plat)) {
            JOptionPane.showMessageDialog(this, "Kendaraan sudah ada di area parkir");
            return;
        }

        String jenis = (String) comboJenis.getSelectedItem();
        Kendaraan k = "MOTOR".equals(jenis) ? new Motor(plat) : new Mobil(plat);   // polymorphism

        int id = dao.simpanMasuk(k);
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data:\n" + dao.pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Kendaraan berhasil masuk\nNo. Karcis : PRK-" + id
                + "\nWaktu Masuk: " + k.getWaktuMasuk().format(FORMAT_WAKTU));
        muatAktif();
        resetForm();
    }

    private void keluar() {
        int baris = tabelAktif.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan terlebih dahulu");
            return;
        }

        String karcis = (String) modelAktif.getValueAt(baris, 0);
        int id = Integer.parseInt(karcis.substring(4));
        String plat = (String) modelAktif.getValueAt(baris, 1);
        String jenis = (String) modelAktif.getValueAt(baris, 2);
        LocalDateTime waktuMasuk = (LocalDateTime) modelAktif.getValueAt(baris, 3);

        LocalDateTime waktuKeluar = LocalDateTime.now();
        long menit = Math.max(0, Duration.between(waktuMasuk, waktuKeluar).toMinutes());

        boolean karcisHilang = checkKarcisHilang.isSelected();
        Kendaraan k = "MOTOR".equals(jenis) ? new Motor(plat, waktuMasuk) : new Mobil(plat, waktuMasuk);
        int tarif = k.hitungTotal(menit);
        int denda = karcisHilang ? k.getDenda() : 0;
        int total = k.hitungTotal(menit, karcisHilang);

        String rincian = "No. Karcis : " + karcis
                + "\nPlat       : " + plat
                + "\nJenis      : " + jenis
                + "\nDurasi     : " + formatDurasi(menit)
                + "\nTarif      : " + Kendaraan.formatRupiah(tarif)
                + "\nDenda      : " + Kendaraan.formatRupiah(denda)
                + "\nTOTAL      : " + Kendaraan.formatRupiah(total)
                + "\n\nProses pembayaran?";
        int pilihan = JOptionPane.showConfirmDialog(this, rincian, "Konfirmasi Pembayaran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        if (!dao.prosesKeluar(id, waktuKeluar, karcisHilang, total)) {
            JOptionPane.showMessageDialog(this, "Gagal memproses keluar:\n" + dao.pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Pembayaran berhasil");
        muatAktif();
        resetForm();
    }

    private void muatAktif() {
        modelAktif.setRowCount(0);
        List<Object[]> data = dao.getAktif();
        if (data == null) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data:\n" + dao.pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalDateTime sekarang = LocalDateTime.now();
        for (Object[] d : data) {
            LocalDateTime masuk = (LocalDateTime) d[3];
            modelAktif.addRow(new Object[] {
                "PRK-" + d[0], d[1], d[2], masuk, hitungDurasiText(masuk, sekarang),
                hitungBiayaText((String) d[2], masuk, sekarang)
            });
        }
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        List<Object[]> data = dao.getRiwayat();
        if (data == null) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat:\n" + dao.pesanError,
                    "Error", JOptionPane.ERROR_MESSAGE);
            labelTotal.setText("Total Pendapatan: " + Kendaraan.formatRupiah(0));
            return;
        }
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi");
        }

        int total = 0;
        for (Object[] d : data) {
            int biaya = (Integer) d[6];
            total += biaya;
            modelRiwayat.addRow(new Object[] {
                "PRK-" + d[0],
                d[1],
                d[2],
                ((LocalDateTime) d[3]).format(FORMAT_WAKTU),
                ((LocalDateTime) d[4]).format(FORMAT_WAKTU),
                ((Boolean) d[5]) ? "Ya" : "Tidak",
                Kendaraan.formatRupiah(biaya)
            });
        }
        labelTotal.setText("Total Pendapatan: " + Kendaraan.formatRupiah(total));
    }

    private void bukaRiwayat() {
        muatRiwayat();
        cardLayout.show(panelUtama, "RIWAYAT");
    }

    private void bukaParkir() {
        cardLayout.show(panelUtama, "PARKIR");
    }

    private void resetForm() {
        fieldPlat.setText("");
        comboJenis.setSelectedIndex(0);
        checkKarcisHilang.setSelected(false);
    }

    public void updateJam(String jam) {
        labelJam.setText(jam);
    }

    public void updateDurasi() {
        LocalDateTime sekarang = LocalDateTime.now();
        for (int i = 0; i < modelAktif.getRowCount(); i++) {
            LocalDateTime masuk = (LocalDateTime) modelAktif.getValueAt(i, 3);
            String jenis = (String) modelAktif.getValueAt(i, 2);
            modelAktif.setValueAt(hitungDurasiText(masuk, sekarang), i, KOLOM_DURASI);
            modelAktif.setValueAt(hitungBiayaText(jenis, masuk, sekarang), i, KOLOM_BIAYA);
        }
    }

    private String hitungDurasiText(LocalDateTime masuk, LocalDateTime sekarang) {
        long detik = Math.max(0, Duration.between(masuk, sekarang).getSeconds());
        return String.format("%02d:%02d:%02d", detik / 3600, (detik % 3600) / 60, detik % 60);
    }

    private String hitungBiayaText(String jenis, LocalDateTime masuk, LocalDateTime sekarang) {
        long menit = Math.max(0, Duration.between(masuk, sekarang).toMinutes());
        Kendaraan k = "MOTOR".equals(jenis) ? new Motor("-", masuk) : new Mobil("-", masuk);
        return Kendaraan.formatRupiah(k.hitungTotal(menit));
    }

    private String formatDurasi(long menit) {
        return (menit / 60) + " jam " + (menit % 60) + " menit";
    }
}