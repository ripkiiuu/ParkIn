import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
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
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

public class MainFrame extends JFrame {

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final String[] PILIHAN_JENIS = {"SEMUA", "MOTOR", "MOBIL"};

    private static final Color WARNA_GELAP = new Color(30, 41, 59);
    private static final Color WARNA_BIRU = new Color(37, 99, 235);
    private static final Color WARNA_HIJAU = new Color(22, 163, 74);
    private static final Color WARNA_MERAH = new Color(220, 38, 38);
    private static final Color WARNA_ABU = new Color(100, 116, 139);
    private static final Color WARNA_LATAR = new Color(241, 245, 249);
    private static final Color WARNA_ZEBRA = new Color(248, 250, 252);
    private static final Color WARNA_GARIS = new Color(226, 232, 240);

    private static final Font FONT_BIASA = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_TEBAL = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 15);

    // Kolom tabel kendaraan aktif. Kolom DATA berisi objek Kendaraan dan tidak ditampilkan.
    private static final int KOLOM_JENIS = 2;
    private static final int KOLOM_BIAYA = 3;
    private static final int KOLOM_DURASI = 4;
    private static final int KOLOM_DATA = 5;

    private final ParkirDAO dao = new ParkirDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelUtama = new JPanel(cardLayout);
    private JamThread jamThread;
    private JLabel labelJam;

    // Halaman Parkir
    private JTextField fieldPlat;
    private JComboBox<String> comboJenis;
    private JTable tabelAktif;
    private DefaultTableModel modelAktif;
    private TableRowSorter<TableModel> sorterAktif;
    private JTextField fieldCariAktif;
    private JComboBox<String> comboFilterAktif;
    private JCheckBox checkKarcisHilang;

    // Halaman Riwayat (pencarian, filter jenis, pagination)
    private DefaultTableModel modelRiwayat;
    private JTextField fieldCariRiwayat;
    private JComboBox<String> comboFilterRiwayat;
    private JComboBox<Integer> comboPerHalaman;
    private JButton tombolSebelum;
    private JButton tombolBerikut;
    private JLabel labelHalaman;
    private JLabel labelTotal;
    private List<Object[]> semuaRiwayat = new ArrayList<>();
    private List<Object[]> hasilFilter = new ArrayList<>();
    private int halaman = 1;

    public MainFrame() {
        setTitle("ParkIn - Sistem Manajemen Parkir");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(ikon("logo").getImage());

        panelUtama.add(buatPanelParkir(), "PARKIR");
        panelUtama.add(buatPanelRiwayat(), "RIWAYAT");

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(buatHeader(), BorderLayout.NORTH);
        isi.add(panelUtama, BorderLayout.CENTER);
        setContentPane(isi);

        try (Connection c = DatabaseHelper.getConnection()) {
            muatAktif();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Koneksi database gagal\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        jamThread = new JamThread(labelJam, this::updateDurasi);
        jamThread.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                jamThread.berhenti();
            }
        });

        setSize(980, 640);
        setLocationRelativeTo(null);
    }

    // ===================== TAMPILAN =====================

    private JPanel buatHeader() {
        JLabel logo = new JLabel(ikon("logo"));
        JLabel nama = new JLabel("ParkIn");
        nama.setFont(new Font("SansSerif", Font.BOLD, 20));
        nama.setForeground(Color.WHITE);
        JLabel subjudul = new JLabel("Sistem Manajemen Parkir");
        subjudul.setForeground(new Color(148, 163, 184));
        subjudul.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(nama);
        teks.add(subjudul);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        kiri.add(logo);
        kiri.add(teks);

        labelJam = new JLabel("00:00:00");
        labelJam.setFont(new Font("SansSerif", Font.BOLD, 30));
        labelJam.setForeground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WARNA_GELAP);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        header.add(kiri, BorderLayout.WEST);
        header.add(labelJam, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelParkir() {
        fieldPlat = new JTextField(14);
        fieldPlat.putClientProperty("JTextField.placeholderText", "Contoh: DR1234AB");
        fieldPlat.addActionListener(e -> masuk());
        comboJenis = new JComboBox<>(new String[] {"MOTOR", "MOBIL"});
        JButton tombolMasuk = buatTombol("Masuk", "masuk", WARNA_HIJAU);
        tombolMasuk.addActionListener(e -> masuk());

        JPanel form = buatKartu(new FlowLayout(FlowLayout.LEFT, 10, 4), "Kendaraan Masuk");
        form.add(new JLabel("Plat Nomor:"));
        form.add(fieldPlat);
        form.add(new JLabel("Jenis:"));
        form.add(comboJenis);
        form.add(tombolMasuk);

        modelAktif = buatModel("Karcis", "Plat", "Jenis", "Estimasi Biaya", "Durasi", "Data");
        tabelAktif = new JTable(modelAktif);
        tabelAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        aturTabel(tabelAktif);
        tabelAktif.removeColumn(tabelAktif.getColumnModel().getColumn(KOLOM_DATA));
        sorterAktif = new TableRowSorter<>(modelAktif);
        tabelAktif.setRowSorter(sorterAktif);
        tabelAktif.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    lihatKarcis();
                }
            }
        });

        fieldCariAktif = buatFieldCari(this::filterAktif);
        comboFilterAktif = buatComboFilter(this::filterAktif);
        JPanel alatTabel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alatTabel.setOpaque(false);
        alatTabel.add(fieldCariAktif);
        alatTabel.add(new JLabel("Jenis:"));
        alatTabel.add(comboFilterAktif);

        JPanel kartuTabel = buatKartu(new BorderLayout(), "Kendaraan di Area Parkir", alatTabel);
        kartuTabel.add(new JScrollPane(tabelAktif), BorderLayout.CENTER);

        checkKarcisHilang = new JCheckBox("Karcis Hilang");
        checkKarcisHilang.setOpaque(false);
        JButton tombolKarcis = buatTombol("Lihat Karcis", "karcis", WARNA_ABU);
        tombolKarcis.addActionListener(e -> lihatKarcis());
        JButton tombolKeluar = buatTombol("Keluar & Bayar", "keluar", WARNA_MERAH);
        tombolKeluar.addActionListener(e -> keluar());
        JButton tombolRiwayat = buatTombol("Riwayat", "riwayat", WARNA_BIRU);
        tombolRiwayat.addActionListener(e -> bukaRiwayat());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        bawah.setOpaque(false);
        bawah.add(checkKarcisHilang);
        bawah.add(tombolKarcis);
        bawah.add(tombolKeluar);
        bawah.add(tombolRiwayat);

        return buatHalaman(form, kartuTabel, bawah);
    }

    private JPanel buatPanelRiwayat() {
        fieldCariRiwayat = buatFieldCari(this::terapkanFilter);
        comboFilterRiwayat = buatComboFilter(this::terapkanFilter);
        comboPerHalaman = new JComboBox<>(new Integer[] {5, 10, 15, 20, 25});
        comboPerHalaman.addActionListener(e -> gantiHalaman(1));

        JPanel atas = buatKartu(new FlowLayout(FlowLayout.LEFT, 10, 4), "Riwayat Transaksi");
        atas.add(fieldCariRiwayat);
        atas.add(new JLabel("Jenis:"));
        atas.add(comboFilterRiwayat);
        atas.add(new JLabel("Tampilkan:"));
        atas.add(comboPerHalaman);
        atas.add(new JLabel("data per halaman"));

        modelRiwayat = buatModel("Karcis", "Plat", "Jenis", "Masuk", "Keluar", "Karcis Hilang", "Biaya");
        JTable tabelRiwayat = new JTable(modelRiwayat);
        aturTabel(tabelRiwayat);
        JPanel kartuTabel = buatKartu(new BorderLayout(), null);
        kartuTabel.add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        tombolSebelum = buatTombol("Sebelumnya", "sebelum", WARNA_BIRU);
        tombolSebelum.addActionListener(e -> gantiHalaman(halaman - 1));
        tombolBerikut = buatTombol("Berikutnya", "berikut", WARNA_BIRU);
        tombolBerikut.setHorizontalTextPosition(SwingConstants.LEFT);
        tombolBerikut.addActionListener(e -> gantiHalaman(halaman + 1));
        labelHalaman = new JLabel("Halaman 1 / 1");

        JPanel paging = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        paging.setOpaque(false);
        paging.add(tombolSebelum);
        paging.add(labelHalaman);
        paging.add(tombolBerikut);

        labelTotal = new JLabel("Total Pendapatan: Rp0");
        labelTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        labelTotal.setForeground(WARNA_HIJAU);
        JButton tombolKembali = buatTombol("Kembali", "kembali", WARNA_ABU);
        tombolKembali.addActionListener(e -> cardLayout.show(panelUtama, "PARKIR"));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        bawah.add(labelTotal, BorderLayout.WEST);
        bawah.add(paging, BorderLayout.CENTER);
        bawah.add(tombolKembali, BorderLayout.EAST);

        return buatHalaman(atas, kartuTabel, bawah);
    }

    /** Susunan halaman: bagian atas, tabel di tengah, tombol di bawah. */
    private JPanel buatHalaman(JPanel atas, JPanel tengah, JPanel bawah) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(WARNA_LATAR);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        panel.add(atas, BorderLayout.NORTH);
        panel.add(tengah, BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatKartu(LayoutManager layout, String judul) {
        return buatKartu(layout, judul, null);
    }

    /** Panel putih seperti "kartu" dengan judul opsional dan komponen tambahan di kanan judul. */
    private JPanel buatKartu(LayoutManager layout, String judul, Component kanan) {
        JPanel kartu = new JPanel(layout);
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARNA_GARIS),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        if (judul == null) {
            return kartu;
        }
        JLabel label = new JLabel(judul);
        label.setFont(FONT_JUDUL);
        label.setForeground(WARNA_GELAP);
        if (layout instanceof BorderLayout) {
            JPanel baris = new JPanel(new BorderLayout());
            baris.setOpaque(false);
            baris.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            baris.add(label, BorderLayout.WEST);
            if (kanan != null) {
                baris.add(kanan, BorderLayout.EAST);
            }
            kartu.add(baris, BorderLayout.NORTH);
        } else {
            label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
            kartu.add(label);
        }
        return kartu;
    }

    private JButton buatTombol(String teks, String namaIkon, Color warna) {
        JButton tombol = new JButton(teks, ikon(namaIkon));
        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFont(FONT_TEBAL);
        tombol.setFocusPainted(false);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tombol;
    }

    /** Kolom pencarian berikon yang langsung menyaring data setiap kali isinya berubah. */
    private JTextField buatFieldCari(Runnable aksi) {
        JTextField field = new JTextField(18);
        field.putClientProperty("JTextField.placeholderText", "Cari no. karcis / plat...");
        field.putClientProperty("JTextField.leadingIcon", ikon("cari_abu"));
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
        return field;
    }

    private JComboBox<String> buatComboFilter(Runnable aksi) {
        JComboBox<String> combo = new JComboBox<>(PILIHAN_JENIS);
        combo.addActionListener(e -> aksi.run());
        return combo;
    }

    private DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Header tabel berwarna, baris zebra, isi rata tengah. */
    private void aturTabel(JTable tabel) {
        tabel.setRowHeight(30);
        tabel.setFont(FONT_BIASA);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(WARNA_GARIS);
        tabel.setSelectionBackground(new Color(191, 219, 254));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBackground(WARNA_GELAP);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_TEBAL);
        header.setPreferredSize(new Dimension(0, 34));
        tabel.getTableHeader().setDefaultRenderer(header);

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : WARNA_ZEBRA);
                }
                return this;
            }
        });
    }

    private ImageIcon ikon(String nama) {
        return new ImageIcon("assets/" + nama + ".png");
    }

    // ===================== AKSI =====================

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
        Kendaraan k = "MOTOR".equals(jenis) ? new Motor(plat) : new Mobil(plat);

        int id = dao.simpanMasuk(k);
        if (id == -1) {
            tampilkanError("Gagal menyimpan data");
            return;
        }
        k.setNoKarcis("PRK-" + id);

        muatAktif();
        resetForm();
        tampilkanKarcis(k);
    }

    private void lihatKarcis() {
        Kendaraan k = getKendaraanTerpilih();
        if (k != null) {
            tampilkanKarcis(k);
        }
    }

    /** Karcis parkir: QR code + data kendaraan + rincian tarif. */
    private void tampilkanKarcis(Kendaraan k) {
        int jamPertama = k.hitungTarif(60);
        int perJam = k.hitungTarif(120) - jamPertama;
        String waktuMasuk = k.getWaktuMasuk().format(FORMAT_WAKTU);

        String rincian = buatRincian(new String[][] {
            {"No. Karcis", k.getNoKarcis()},
            {"Plat", k.getPlat()},
            {"Jenis", k.getJenis()},
            {"Waktu Masuk", waktuMasuk},
            {"Tarif 1 Jam Pertama", Kendaraan.formatRupiah(jamPertama)},
            {"Tarif Per Jam Berikutnya", Kendaraan.formatRupiah(perJam)},
            {"Denda Karcis Hilang", Kendaraan.formatRupiah(k.getDenda())},
            {"Estimasi Biaya Saat Ini", "<b>" + hitungBiayaText(k, LocalDateTime.now()) + "</b>"},
        });
        String isiQr = k.getNoKarcis() + "|" + k.getPlat() + "|" + k.getJenis() + "|" + waktuMasuk;

        JPanel panel = new JPanel(new BorderLayout(15, 0));
        panel.add(new JLabel(new ImageIcon(buatQR(isiQr, 170))), BorderLayout.WEST);
        panel.add(new JLabel(rincian), BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, "Karcis Parkir", JOptionPane.PLAIN_MESSAGE);
    }

    private void keluar() {
        Kendaraan k = getKendaraanTerpilih();
        if (k == null) {
            return;
        }

        LocalDateTime waktuKeluar = LocalDateTime.now();
        long menit = hitungMenit(k.getWaktuMasuk(), waktuKeluar);
        boolean karcisHilang = checkKarcisHilang.isSelected();
        int total = k.hitungTotal(menit, karcisHilang);

        String rincian = buatRincian(new String[][] {
            {"No. Karcis", k.getNoKarcis()},
            {"Plat", k.getPlat()},
            {"Jenis", k.getJenis()},
            {"Waktu Masuk", k.getWaktuMasuk().format(FORMAT_WAKTU)},
            {"Waktu Keluar", waktuKeluar.format(FORMAT_WAKTU)},
            {"Durasi", (menit / 60) + " jam " + (menit % 60) + " menit"},
            {"Tarif", Kendaraan.formatRupiah(k.hitungTotal(menit))},
            {"Denda", Kendaraan.formatRupiah(karcisHilang ? k.getDenda() : 0)},
            {"TOTAL", "<b style='font-size:13px'>" + Kendaraan.formatRupiah(total) + "</b>"},
        }).replace("</html>", "<br>Proses pembayaran?</html>");

        int pilihan = JOptionPane.showConfirmDialog(this, rincian, "Konfirmasi Pembayaran",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        int id = Integer.parseInt(k.getNoKarcis().substring(4));
        if (!dao.prosesKeluar(id, waktuKeluar, karcisHilang, total)) {
            tampilkanError("Gagal memproses keluar");
            return;
        }

        JOptionPane.showMessageDialog(this, "Pembayaran berhasil");
        muatAktif();
        resetForm();
    }

    /** Mengambil objek Kendaraan dari baris yang dipilih (memperhitungkan filter tabel). */
    private Kendaraan getKendaraanTerpilih() {
        int baris = tabelAktif.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan terlebih dahulu");
            return null;
        }
        return (Kendaraan) modelAktif.getValueAt(tabelAktif.convertRowIndexToModel(baris), KOLOM_DATA);
    }

    private void bukaRiwayat() {
        muatRiwayat();
        cardLayout.show(panelUtama, "RIWAYAT");
    }

    private void resetForm() {
        fieldPlat.setText("");
        comboJenis.setSelectedIndex(0);
        checkKarcisHilang.setSelected(false);
    }

    // ===================== DATA =====================

    private void muatAktif() {
        List<Object[]> data = dao.getAktif();
        if (data == null) {
            tampilkanError("Gagal memuat data");
            return;
        }
        modelAktif.setRowCount(0);
        LocalDateTime sekarang = LocalDateTime.now();
        for (Object[] d : data) {
            Kendaraan k = buatKendaraan((String) d[2], (String) d[1], (LocalDateTime) d[3]);
            k.setNoKarcis("PRK-" + d[0]);
            modelAktif.addRow(new Object[] {
                k.getNoKarcis(), k.getPlat(), k.getJenis(),
                hitungBiayaText(k, sekarang), hitungDurasiText(k, sekarang), k
            });
        }
    }

    /** Menyaring tabel kendaraan aktif berdasarkan kata kunci dan jenis kendaraan. */
    private void filterAktif() {
        List<RowFilter<Object, Object>> syarat = new ArrayList<>();
        String kata = fieldCariAktif.getText().trim();
        if (!kata.isEmpty()) {
            syarat.add(RowFilter.regexFilter("(?i)" + Pattern.quote(kata), 0, 1));
        }
        String jenis = (String) comboFilterAktif.getSelectedItem();
        if (!"SEMUA".equals(jenis)) {
            syarat.add(RowFilter.regexFilter("^" + jenis + "$", KOLOM_JENIS));
        }
        sorterAktif.setRowFilter(RowFilter.andFilter(syarat));
    }

    private void muatRiwayat() {
        List<Object[]> data = dao.getRiwayat();
        if (data == null) {
            tampilkanError("Gagal memuat riwayat");
            data = new ArrayList<>();
        } else if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada transaksi");
        }
        semuaRiwayat = data;
        fieldCariRiwayat.setText("");
        comboFilterRiwayat.setSelectedIndex(0);
        terapkanFilter();
    }

    /** Menyaring riwayat berdasarkan no. karcis/plat dan jenis, lalu menghitung total pendapatan. */
    private void terapkanFilter() {
        String kata = fieldCariRiwayat.getText().trim().toUpperCase();
        String jenis = (String) comboFilterRiwayat.getSelectedItem();
        hasilFilter = new ArrayList<>();
        int total = 0;
        for (Object[] d : semuaRiwayat) {
            boolean cocokKata = ("PRK-" + d[0]).contains(kata) || ((String) d[1]).contains(kata);
            boolean cocokJenis = "SEMUA".equals(jenis) || jenis.equals(d[2]);
            if (cocokKata && cocokJenis) {
                hasilFilter.add(d);
                total += (Integer) d[6];
            }
        }
        labelTotal.setText("Total Pendapatan: " + Kendaraan.formatRupiah(total));
        gantiHalaman(1);
    }

    /** Menampilkan satu halaman data hasil filter (pagination). */
    private void gantiHalaman(int nomor) {
        int perHalaman = (Integer) comboPerHalaman.getSelectedItem();
        int jumlahData = hasilFilter.size();
        int totalHalaman = Math.max(1, (jumlahData + perHalaman - 1) / perHalaman);
        halaman = Math.max(1, Math.min(nomor, totalHalaman));

        int awal = (halaman - 1) * perHalaman;
        int akhir = Math.min(awal + perHalaman, jumlahData);

        modelRiwayat.setRowCount(0);
        for (Object[] d : hasilFilter.subList(awal, akhir)) {
            modelRiwayat.addRow(new Object[] {
                "PRK-" + d[0], d[1], d[2],
                ((LocalDateTime) d[3]).format(FORMAT_WAKTU),
                ((LocalDateTime) d[4]).format(FORMAT_WAKTU),
                (Boolean) d[5] ? "Ya" : "Tidak",
                Kendaraan.formatRupiah((Integer) d[6])
            });
        }

        labelHalaman.setText("Halaman " + halaman + " / " + totalHalaman + "  (" + jumlahData + " data)");
        tombolSebelum.setEnabled(halaman > 1);
        tombolBerikut.setEnabled(halaman < totalHalaman);
    }

    // ===================== REALTIME (dipanggil JamThread tiap detik) =====================

    /** Memperbarui estimasi biaya dan durasi kendaraan aktif secara realtime. */
    public void updateDurasi() {
        LocalDateTime sekarang = LocalDateTime.now();
        for (int i = 0; i < modelAktif.getRowCount(); i++) {
            Kendaraan k = (Kendaraan) modelAktif.getValueAt(i, KOLOM_DATA);
            modelAktif.setValueAt(hitungBiayaText(k, sekarang), i, KOLOM_BIAYA);
            modelAktif.setValueAt(hitungDurasiText(k, sekarang), i, KOLOM_DURASI);
        }
    }

    // ===================== HELPER =====================

    private Kendaraan buatKendaraan(String jenis, String plat, LocalDateTime waktuMasuk) {
        return "MOTOR".equals(jenis) ? new Motor(plat, waktuMasuk) : new Mobil(plat, waktuMasuk);
    }

    private long hitungMenit(LocalDateTime masuk, LocalDateTime sampai) {
        return Math.max(0, Duration.between(masuk, sampai).toMinutes());
    }

    private String hitungBiayaText(Kendaraan k, LocalDateTime sekarang) {
        return Kendaraan.formatRupiah(k.hitungTotal(hitungMenit(k.getWaktuMasuk(), sekarang)));
    }

    private String hitungDurasiText(Kendaraan k, LocalDateTime sekarang) {
        long detik = Math.max(0, Duration.between(k.getWaktuMasuk(), sekarang).getSeconds());
        return String.format("%02d:%02d:%02d", detik / 3600, (detik % 3600) / 60, detik % 60);
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan + ":\n" + dao.getPesanError(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Membuat tabel rincian (label : nilai) dalam format HTML untuk dialog. */
    private String buatRincian(String[][] baris) {
        StringBuilder sb = new StringBuilder("<html><table>");
        for (String[] b : baris) {
            sb.append("<tr><td>").append(b[0]).append("</td><td>: ").append(b[1]).append("</td></tr>");
        }
        return sb.append("</table></html>").toString();
    }

    /** Membuat gambar QR code menggunakan library ZXing. */
    private BufferedImage buatQR(String isi, int ukuran) {
        BufferedImage gambar = new BufferedImage(ukuran, ukuran, BufferedImage.TYPE_INT_RGB);
        try {
            BitMatrix matrix = new QRCodeWriter().encode(isi, BarcodeFormat.QR_CODE, ukuran, ukuran);
            for (int x = 0; x < ukuran; x++) {
                for (int y = 0; y < ukuran; y++) {
                    gambar.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
        } catch (WriterException e) {
            JOptionPane.showMessageDialog(this, "Gagal membuat QR code: " + e.getMessage());
        }
        return gambar;
    }
}
