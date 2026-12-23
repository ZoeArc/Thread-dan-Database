import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormMahasiswa extends JFrame {
    private final MahasiswaDAO dao = new MahasiswaDAO();

    private final JTextField txtNim = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBersih = new JButton("Bersihkan");
    private final JLabel lblStatus = new JLabel("Siap");
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"NIM", "Nama", "Prodi"}, 0);
    private final JTable tabel = new JTable(model);

    public FormMahasiswa() {
        super("Data Mahasiswa");

        JPanel input = new JPanel(new GridLayout(3, 2, 5, 5));
        input.add(new JLabel("NIM"));
        input.add(txtNim);
        input.add(new JLabel("Nama"));
        input.add(txtNama);
        input.add(new JLabel("Prodi"));
        input.add(txtProdi);

        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(input, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
        tabel.setDefaultEditor(Object.class, null); // tabel tidak bisa diketik

        btnSimpan.addActionListener(e -> {
            if (formLengkap()) proses("Saving...", "SIMPAN", bacaForm());
        });

        btnUbah.addActionListener(e -> {
            if (formLengkap()) proses("Updating...", "UBAH", bacaForm());
        });

        btnHapus.addActionListener(e -> {
            if (!formLengkap()) return;
            int jawab = JOptionPane.showConfirmDialog(this, "Hapus data ini?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (jawab == JOptionPane.YES_OPTION) {
                proses("Deleting...", "HAPUS", bacaForm());
            }
        });

        btnBersih.addActionListener(e -> bersihkan());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            int i = tabel.getSelectedRow();
            if (i >= 0) {
                txtNim.setText(model.getValueAt(i, 0).toString());
                txtNama.setText(model.getValueAt(i, 1).toString());
                txtProdi.setText(model.getValueAt(i, 2).toString());
                txtNim.setEditable(false);
            }
        });

        setSize(550, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        proses("Loading...", "MUAT", null);
    }

    // Pola: disable tombol -> label -> DB di thread -> invokeLater -> GUI
    private void proses(String pesan, String aksi, Mahasiswa m) {
        aturTombol(false);
        lblStatus.setText(pesan);

        new Thread(() -> {
            try {
                Thread.sleep(800); // agar status terlihat saat demo

                if (aksi.equals("SIMPAN")) {
                    dao.tambah(m);
                } else if (aksi.equals("UBAH")) {
                    dao.ubah(m);
                } else if (aksi.equals("HAPUS")) {
                    dao.hapus(m.getNim());
                }
                List<Mahasiswa> daftar = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    tampilkan(daftar);
                    bersihkan();
                    lblStatus.setText("Berhasil");
                    aturTombol(true);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + e.getMessage());
                    aturTombol(true);
                });
            }
        }).start();
    }

    private void aturTombol(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
    }

    private boolean formLengkap() {
        if (txtNim.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || txtProdi.getText().trim().isEmpty()) {
            lblStatus.setText("Semua kolom wajib diisi");
            return false;
        }
        return true;
    }

    private Mahasiswa bacaForm() {
        return new Mahasiswa(txtNim.getText().trim(),
                txtNama.getText().trim(),
                txtProdi.getText().trim());
    }

    private void tampilkan(List<Mahasiswa> daftar) {
        model.setRowCount(0);
        for (Mahasiswa m : daftar) {
            model.addRow(new Object[]{m.getNim(), m.getNama(), m.getProdi()});
        }
    }

    private void bersihkan() {
        txtNim.setText("");
        txtNama.setText("");
        txtProdi.setText("");
        txtNim.setEditable(true);
        tabel.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormMahasiswa().setVisible(true));
    }
}