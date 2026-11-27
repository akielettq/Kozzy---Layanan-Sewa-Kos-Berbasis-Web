package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.AdminController;
import com.kozzy.models.Fasilitas;
import com.kozzy.models.Kamar;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminKamarPanel: CRUD Kamar lengkap selaras dengan Kozzy_PHP/admin_kamar.php
 * (Tambah kamar, Edit kamar & 16 checkbox fasilitas, Hapus kamar dengan penguncian kamar terisi).
 */
public class AdminKamarPanel extends JPanel {
    public interface AdminKamarCallback {
        void onBackToAdmin();
    }

    private final AdminKamarCallback callback;
    private final AdminController controller = new AdminController();

    private JLabel lblTotal, lblTersedia, lblTerisi, lblPerbaikan;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Kamar> kamarList = new ArrayList<>();
    private JButton btnEdit, btnHapus;

    public AdminKamarPanel(AdminKamarCallback callback) {
        this.callback = callback;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Kelola Kamar (CRUD)");
        lblTitle.setFont(UITheme.FONT_HEADER);
        titleBox.add(lblTitle);
        JLabel lblSub = new JLabel("Tambah, lihat, ubah, atur fasilitas, dan hapus data kamar kos.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(lblSub);
        titleRow.add(titleBox, BorderLayout.WEST);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topBtns.setOpaque(false);
        JButton btnBack = UITheme.createSecondaryButton("← Panel Admin");
        btnBack.addActionListener(e -> { if (callback != null) callback.onBackToAdmin(); });
        JButton btnTambah = UITheme.createPrimaryButton("+ Tambah Kamar");
        btnTambah.addActionListener(e -> openKamarFormDialog(null));
        topBtns.add(btnBack);
        topBtns.add(btnTambah);
        titleRow.add(topBtns, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setOpaque(false);
        lblTotal = new JLabel("0");
        lblTersedia = new JLabel("0");
        lblTerisi = new JLabel("0");
        lblPerbaikan = new JLabel("0");
        stats.add(statCard("Total Kamar", lblTotal, UITheme.TEXT_DARK));
        stats.add(statCard("Tersedia", lblTersedia, UITheme.PRIMARY));
        stats.add(statCard("Terisi", lblTerisi, UITheme.ACCENT));
        stats.add(statCard("Perbaikan", lblPerbaikan, UITheme.WARNING));
        header.add(stats, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        JPanel tableCard = UITheme.createCardPanel(14);
        tableCard.setLayout(new BorderLayout(0, 10));

        String[] cols = {"Kode", "Tipe", "Harga / Bulan", "Status", "Terisi Hingga", "Fasilitas"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(65);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(380);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelectionButtons();
        });
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomBar.setOpaque(false);
        btnEdit = UITheme.createSecondaryButton("Edit Kamar Terpilih");
        btnEdit.setEnabled(false);
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0 && row < kamarList.size()) openKamarFormDialog(kamarList.get(row));
        });

        btnHapus = UITheme.createDangerButton("Hapus Kamar Terpilih");
        btnHapus.setEnabled(false);
        btnHapus.addActionListener(e -> hapusKamarTerpilih());

        bottomBar.add(btnEdit);
        bottomBar.add(btnHapus);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        kamarList = controller.getAllKamar();
        int tersedia = 0, terisi = 0, perbaikan = 0;
        tableModel.setRowCount(0);

        for (Kamar k : kamarList) {
            if ("tersedia".equalsIgnoreCase(k.getStatus())) tersedia++;
            else if ("terisi".equalsIgnoreCase(k.getStatus())) terisi++;
            else perbaikan++;

            tableModel.addRow(new Object[]{
                    k.getKodeKamar(),
                    k.getTipe().toUpperCase(),
                    k.formatRupiah(),
                    "pemeliharaan".equalsIgnoreCase(k.getStatus()) ? "PERBAIKAN" : k.getStatus().toUpperCase(),
                    k.getTerisiHingga() != null ? UITheme.formatTanggal(k.getTerisiHingga()) : "—",
                    k.getFasilitasText()
            });
        }

        lblTotal.setText(String.valueOf(kamarList.size()));
        lblTersedia.setText(String.valueOf(tersedia));
        lblTerisi.setText(String.valueOf(terisi));
        lblPerbaikan.setText(String.valueOf(perbaikan));
        updateSelectionButtons();
    }

    private void updateSelectionButtons() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= kamarList.size()) {
            btnEdit.setEnabled(false);
            btnHapus.setEnabled(false);
            return;
        }
        Kamar k = kamarList.get(row);
        boolean locked = "terisi".equalsIgnoreCase(k.getStatus());
        btnEdit.setEnabled(!locked);
        btnHapus.setEnabled(!locked);
        if (locked) {
            btnEdit.setToolTipText("Kamar sedang terisi, tidak bisa diubah");
            btnHapus.setToolTipText("Kamar sedang terisi, tidak bisa dihapus");
        } else {
            btnEdit.setToolTipText(null);
            btnHapus.setToolTipText(null);
        }
    }

    private void hapusKamarTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= kamarList.size()) return;
        Kamar k = kamarList.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus kamar " + k.getKodeKamar() + "? Data yang dihapus tidak bisa dikembalikan.",
                "Konfirmasi Hapus Kamar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            String err = controller.hapusKamar(k.getKodeKamar());
            if (err == null) {
                JOptionPane.showMessageDialog(this, "Kamar " + k.getKodeKamar() + " berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, err, "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void openKamarFormDialog(Kamar editTarget) {
        boolean isTambah = (editTarget == null);
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, isTambah ? "Tambah Kamar" : "Edit Kamar " + editTarget.getKodeKamar(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(540, 580);
        dlg.setLocationRelativeTo(owner);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(UITheme.BG_CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JTextField txtKode = new JTextField(isTambah ? "" : editTarget.getKodeKamar());
        txtKode.setEditable(isTambah);
        txtKode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtKode.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbTipe = new JComboBox<>(new String[]{"putra", "putri"});
        if (!isTambah) cmbTipe.setSelectedItem(editTarget.getTipe().toLowerCase());
        cmbTipe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbTipe.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtHarga = new JTextField(isTambah ? "" : String.valueOf(editTarget.getHarga()));
        txtHarga.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtHarga.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"tersedia", "pemeliharaan"});
        if (!isTambah && "pemeliharaan".equalsIgnoreCase(editTarget.getStatus())) cmbStatus.setSelectedItem("pemeliharaan");
        cmbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtDesc = new JTextArea(isTambah ? "" : (editTarget.getDeskripsi() != null ? editTarget.getDeskripsi() : ""), 3, 30);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));

        form.add(label("Kode Kamar (cth. A-21)")); form.add(txtKode); form.add(Box.createVerticalStrut(8));
        form.add(label("Tipe Kos")); form.add(cmbTipe); form.add(Box.createVerticalStrut(8));
        form.add(label("Harga per Bulan (Rp)")); form.add(txtHarga); form.add(Box.createVerticalStrut(8));
        form.add(label("Status (tersedia / pemeliharaan)")); form.add(cmbStatus); form.add(Box.createVerticalStrut(8));
        form.add(label("Deskripsi")); form.add(descScroll); form.add(Box.createVerticalStrut(10));
        form.add(label("Fasilitas Kamar:"));

        List<Fasilitas> allFas = controller.getAllFasilitas();
        List<JCheckBox> cbList = new ArrayList<>();
        JPanel fasGrid = new JPanel(new GridLayout(0, 2, 8, 4));
        fasGrid.setOpaque(false);
        fasGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        List<Integer> selectedIds = isTambah ? new ArrayList<>() : editTarget.getIdFasilitasList();
        for (Fasilitas f : allFas) {
            JCheckBox cb = new JCheckBox(f.getNamaFasilitas(), selectedIds.contains(f.getIdFasilitas()));
            cb.setOpaque(false);
            cb.putClientProperty("fid", f.getIdFasilitas());
            cbList.add(cb);
            fasGrid.add(cb);
        }
        form.add(fasGrid);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        dlg.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_KARTU);
        JButton btnBatal = UITheme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dlg.dispose());
        JButton btnSimpan = UITheme.createPrimaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            List<Integer> chosenIds = new ArrayList<>();
            for (JCheckBox cb : cbList) {
                if (cb.isSelected()) chosenIds.add((Integer) cb.getClientProperty("fid"));
            }
            String err = controller.simpanKamar(
                    isTambah,
                    txtKode.getText(),
                    String.valueOf(cmbTipe.getSelectedItem()),
                    txtHarga.getText(),
                    String.valueOf(cmbStatus.getSelectedItem()),
                    txtDesc.getText(),
                    chosenIds);
            if (err == null) {
                JOptionPane.showMessageDialog(dlg, "Data kamar berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(dlg, err, "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(btnBatal);
        footer.add(btnSimpan);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel statCard(String title, JLabel val, Color color) {
        JPanel card = UITheme.createCardPanel(12);
        card.setLayout(new BorderLayout(0, 4));
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_MUTED);
        card.add(t, BorderLayout.NORTH);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(color);
        card.add(val, BorderLayout.CENTER);
        return card;
    }
}
