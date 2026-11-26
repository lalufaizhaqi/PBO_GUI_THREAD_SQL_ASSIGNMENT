import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FilmApp extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_film";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private final JTextField tfJudul = new JTextField();
    private final JTextField tfSutradara = new JTextField();
    private final JComboBox<String> cbGenre = new JComboBox<>(new String[] {
            "Action", "Adventure", "Animation", "Comedy", "Crime",
            "Drama", "Horror", "Romance", "Sci-Fi", "Thriller"
    });
    private final JSpinner spTahun = new JSpinner(new SpinnerNumberModel(2024, 1900, 2100, 1));
    private final JSpinner spRating = new JSpinner(new SpinnerNumberModel(7.5, 0.0, 10.0, 0.1));

    private final JTextField tfCari = new JTextField(18);
    private final JLabel lblStatus = new JLabel("Siap");

    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");
    private final JButton btnCari = new JButton("Cari");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Judul Film", "Sutradara", "Genre", "Tahun", "Rating" }, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private int selectedId = -1;

    @FunctionalInterface
    private interface DbTask {
        void run(Connection con) throws SQLException;
    }

    public FilmApp() {
        super("Daftar Film (Movie List Management)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 560);
        setLocationRelativeTo(null);
        buildUI();
        loadData();
    }

    private void buildUI() {
        cbGenre.setEditable(true);
        spTahun.setEditor(new JSpinner.NumberEditor(spTahun, "#"));
        spRating.setEditor(new JSpinner.NumberEditor(spRating, "0.0"));

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Judul Film"));
        form.add(tfJudul);
        form.add(new JLabel("Sutradara"));
        form.add(tfSutradara);
        form.add(new JLabel("Genre"));
        form.add(cbGenre);
        form.add(new JLabel("Tahun Rilis"));
        form.add(spTahun);
        form.add(new JLabel("Rating (0.0 - 10.0)"));
        form.add(spRating);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnTambah);
        buttons.add(btnUbah);
        buttons.add(btnHapus);
        buttons.add(btnBersih);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setBorder(new EmptyBorder(12, 12, 6, 12));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        search.add(new JLabel("Cari judul / sutradara / genre:"));
        search.add(tfCari);
        search.add(btnCari);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(4).setMaxWidth(65);
        table.getColumnModel().getColumn(5).setMaxWidth(65);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new EmptyBorder(0, 12, 0, 12));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        lblStatus.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> loadData());
        tfCari.addActionListener(e -> loadData());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                isiFormDariTabel();
        });
    }

    private void loadData() {
        String kw = "%" + tfCari.getText().trim() + "%";
        List<Object[]> rows = new ArrayList<>();

        runDb("Memuat data film...", con -> {
            String sql = "SELECT id, judul, sutradara, genre, tahun_rilis, rating FROM film "
                    + "WHERE judul LIKE ? OR sutradara LIKE ? OR genre LIKE ? ORDER BY id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, kw);
                ps.setString(2, kw);
                ps.setString(3, kw);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new Object[] {
                                rs.getInt("id"),
                                rs.getString("judul"),
                                rs.getString("sutradara"),
                                rs.getString("genre"),
                                rs.getInt("tahun_rilis"),
                                rs.getDouble("rating")
                        });
                    }
                }
            }
        }, () -> {
            model.setRowCount(0);
            for (Object[] r : rows)
                model.addRow(r);
            lblStatus.setText(rows.size() + " film ditampilkan");
        });
    }

    private void tambah() {
        if (!valid())
            return;
        String judul = tfJudul.getText().trim();
        String sutradara = tfSutradara.getText().trim();
        String genre = String.valueOf(cbGenre.getSelectedItem()).trim();
        int tahun = getTahun();
        double rating = getRating();

        runDb("Menyimpan data film...", con -> {
            String sql = "INSERT INTO film (judul, sutradara, genre, tahun_rilis, rating) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, judul);
                ps.setString(2, sutradara);
                ps.setString(3, genre);
                ps.setInt(4, tahun);
                ps.setDouble(5, rating);
                ps.executeUpdate();
            }
        }, () -> {
            bersihkan();
            loadData();
        });
    }

    private void ubah() {
        if (selectedId < 0) {
            peringatan("Pilih dulu data film di tabel yang ingin diubah.");
            return;
        }
        if (!valid())
            return;
        int id = selectedId;
        String judul = tfJudul.getText().trim();
        String sutradara = tfSutradara.getText().trim();
        String genre = String.valueOf(cbGenre.getSelectedItem()).trim();
        int tahun = getTahun();
        double rating = getRating();

        runDb("Memperbarui data film...", con -> {
            String sql = "UPDATE film SET judul = ?, sutradara = ?, genre = ?, tahun_rilis = ?, rating = ? WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, judul);
                ps.setString(2, sutradara);
                ps.setString(3, genre);
                ps.setInt(4, tahun);
                ps.setDouble(5, rating);
                ps.setInt(6, id);
                ps.executeUpdate();
            }
        }, () -> {
            bersihkan();
            loadData();
        });
    }

    private void hapus() {
        if (selectedId < 0) {
            peringatan("Pilih dulu data film di tabel yang ingin dihapus.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus film yang dipilih?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION)
            return;
        int id = selectedId;

        runDb("Menghapus data film...", con -> {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM film WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }, () -> {
            bersihkan();
            loadData();
        });
    }

    private void runDb(String pesan, DbTask task, Runnable onSuccess) {
        setButtonsEnabled(false);
        lblStatus.setText(pesan);

        Thread worker = new Thread(() -> {
            try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                con.setAutoCommit(false);
                try {
                    task.run(con);
                    con.commit();
                } catch (SQLException e) {
                    con.rollback();
                    throw e;
                }

                SwingUtilities.invokeLater(() -> {
                    setButtonsEnabled(true);
                    lblStatus.setText("Berhasil");
                    if (onSuccess != null)
                        onSuccess.run();
                });

            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setButtonsEnabled(true);
                    lblStatus.setText("Gagal terhubung / query error");
                    JOptionPane.showMessageDialog(this,
                            "Operasi database gagal:\n" + ex.getMessage()
                                    + "\n\nPastikan MySQL di XAMPP sudah aktif dan database 'db_film' sudah dibuat.",
                            "Error Database", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-film-worker");
        worker.start();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnTambah.setEnabled(enabled);
        btnUbah.setEnabled(enabled);
        btnHapus.setEnabled(enabled);
        btnBersih.setEnabled(enabled);
        btnCari.setEnabled(enabled);
    }

    private void isiFormDariTabel() {
        int row = table.getSelectedRow();
        if (row < 0)
            return;
        selectedId = (int) model.getValueAt(row, 0);
        tfJudul.setText(String.valueOf(model.getValueAt(row, 1)));
        tfSutradara.setText(String.valueOf(model.getValueAt(row, 2)));
        cbGenre.setSelectedItem(model.getValueAt(row, 3));
        spTahun.setValue(((Number) model.getValueAt(row, 4)).intValue());
        spRating.setValue(((Number) model.getValueAt(row, 5)).doubleValue());
    }

    private void bersihkan() {
        selectedId = -1;
        tfJudul.setText("");
        tfSutradara.setText("");
        cbGenre.setSelectedIndex(0);
        spTahun.setValue(2024);
        spRating.setValue(7.5);
        table.clearSelection();
    }

    private boolean valid() {
        if (tfJudul.getText().trim().isEmpty()) {
            peringatan("Judul film tidak boleh kosong.");
            return false;
        }
        if (tfSutradara.getText().trim().isEmpty()) {
            peringatan("Nama sutradara tidak boleh kosong.");
            return false;
        }
        Object g = cbGenre.getSelectedItem();
        if (g == null || g.toString().trim().isEmpty()) {
            peringatan("Genre tidak boleh kosong.");
            return false;
        }
        return true;
    }

    private int getTahun() {
        try {
            spTahun.commitEdit();
        } catch (java.text.ParseException ignored) {
        }
        return ((Number) spTahun.getValue()).intValue();
    }

    private double getRating() {
        try {
            spRating.commitEdit();
        } catch (java.text.ParseException ignored) {
        }
        double v = ((Number) spRating.getValue()).doubleValue();
        return Math.round(v * 10) / 10.0;
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new FilmApp().setVisible(true));
    }
}
//alhamdulillah selesai