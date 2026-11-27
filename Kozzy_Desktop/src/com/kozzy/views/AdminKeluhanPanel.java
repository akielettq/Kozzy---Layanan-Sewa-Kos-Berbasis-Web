package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.KeluhanController;
import com.kozzy.models.Keluhan;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * AdminKeluhanPanel: Manajemen laporan keluhan penghuni selaras dengan Kozzy_PHP/admin_keluhan.php.
 */
public class AdminKeluhanPanel extends JPanel {
    public interface AdminKeluhanCallback {
        void onBackToAdmin();
        void onKeluhanUpdated();
    }

    private final AdminKeluhanCallback callback;
    private final KeluhanController controller = new KeluhanController();

    private String filterStatus = "semua";
    private JLabel lblBaru, lblDiproses, lblSelesai, lblTotal;
    private JButton btnSemua, btnBaru, btnDiproses, btnSelesai;
    private JPanel listPanel;

    public AdminKeluhanPanel(AdminKeluhanCallback callback) {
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
        JLabel lblTitle = new JLabel("Keluhan Penghuni");
        lblTitle.setFont(UITheme.FONT_HEADER);
        titleBox.add(lblTitle);
        JLabel lblSub = new JLabel("Tangani laporan kerusakan dari penghuni, ubah status, dan beri catatan.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(lblSub);
        titleRow.add(titleBox, BorderLayout.WEST);

        JButton btnBack = UITheme.createSecondaryButton("← Panel Admin");
        btnBack.addActionListener(e -> { if (callback != null) callback.onBackToAdmin(); });
        titleRow.add(btnBack, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setOpaque(false);
        lblBaru = new JLabel("0");
        lblDiproses = new JLabel("0");
        lblSelesai = new JLabel("0");
        lblTotal = new JLabel("0");
        stats.add(statCard("Baru", lblBaru, UITheme.DANGER));
        stats.add(statCard("Diproses", lblDiproses, UITheme.WARNING));
        stats.add(statCard("Selesai", lblSelesai, UITheme.PRIMARY));
        stats.add(statCard("Total", lblTotal, UITheme.TEXT_DARK));
        header.add(stats, BorderLayout.CENTER);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterRow.setOpaque(false);
        btnSemua = createFilterBtn("Semua", "semua");
        btnBaru = createFilterBtn("Baru", "baru");
        btnDiproses = createFilterBtn("Diproses", "diproses");
        btnSelesai = createFilterBtn("Selesai", "selesai");
        filterRow.add(btnSemua);
        filterRow.add(btnBaru);
        filterRow.add(btnDiproses);
        filterRow.add(btnSelesai);
        header.add(filterRow, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(listPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    private JButton createFilterBtn(String text, String key) {
        JButton b = UITheme.createSecondaryButton(text);
        b.addActionListener(e -> {
            filterStatus = key;
            refreshData();
        });
        return b;
    }

    public void refreshData() {
        List<Keluhan> all = controller.getAllKeluhan("semua");
        int baru = 0, diproses = 0, selesai = 0;
        for (Keluhan kl : all) {
            if ("baru".equalsIgnoreCase(kl.getStatus())) baru++;
            else if ("diproses".equalsIgnoreCase(kl.getStatus())) diproses++;
            else if ("selesai".equalsIgnoreCase(kl.getStatus())) selesai++;
        }
        lblBaru.setText(String.valueOf(baru));
        lblDiproses.setText(String.valueOf(diproses));
        lblSelesai.setText(String.valueOf(selesai));
        lblTotal.setText(String.valueOf(all.size()));

        styleFilter(btnSemua, "semua".equals(filterStatus));
        styleFilter(btnBaru, "baru".equals(filterStatus));
        styleFilter(btnDiproses, "diproses".equals(filterStatus));
        styleFilter(btnSelesai, "selesai".equals(filterStatus));

        List<Keluhan> filtered = "semua".equals(filterStatus) ? all : controller.getAllKeluhan(filterStatus);
        listPanel.removeAll();

        if (filtered.isEmpty()) {
            JPanel empty = UITheme.createCardPanel(20);
            empty.setLayout(new BorderLayout());
            JLabel l = new JLabel("Tidak ada keluhan untuk filter ini. Semua beres!", SwingConstants.CENTER);
            l.setForeground(UITheme.TEXT_MUTED);
            empty.add(l, BorderLayout.CENTER);
            listPanel.add(empty);
        } else {
            for (Keluhan kl : filtered) {
                listPanel.add(createKeluhanCard(kl));
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createKeluhanCard(Keluhan kl) {
        JPanel card = UITheme.createCardPanel(14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.setOpaque(false);
        JLabel lblKat = new JLabel(kl.getLabelKategori());
        lblKat.setFont(UITheme.FONT_TITLE);
        left.add(lblKat);
        if (kl.getTipeKamar() != null) left.add(UITheme.createStatusBadge(kl.getTipeKamar()));
        left.add(UITheme.createStatusBadge(kl.getStatus()));
        top.add(left, BorderLayout.WEST);

        JLabel lblId = new JLabel("#" + kl.getIdKeluhan() + " · " + UITheme.formatTanggal(kl.getCreatedAt()));
        lblId.setFont(UITheme.FONT_SMALL);
        lblId.setForeground(UITheme.TEXT_MUTED);
        top.add(lblId, BorderLayout.EAST);
        card.add(top);

        JLabel lblMeta = new JLabel("Kamar " + kl.getKodeKamar() + " · " + nonEmpty(kl.getNamaPenghuni())
                + " · WA: " + nonEmpty(kl.getNoTeleponPenghuni()));
        lblMeta.setFont(UITheme.FONT_SMALL);
        lblMeta.setForeground(UITheme.TEXT_MUTED);
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblMeta);
        card.add(Box.createVerticalStrut(6));

        JLabel lblDesc = new JLabel("<html><body style='width:680px;'>" + escapeHtml(kl.getDeskripsi()) + "</body></html>");
        lblDesc.setFont(UITheme.FONT_BODY);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblDesc);

        if (kl.getFoto() != null && !kl.getFoto().isEmpty()) {
            card.add(Box.createVerticalStrut(6));
            JButton btnFoto = UITheme.createSecondaryButton("Lihat Foto Keluhan");
            btnFoto.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnFoto.addActionListener(e -> UITheme.showImagePreviewDialog(
                    this, "Foto Keluhan #" + kl.getIdKeluhan(), kl.getFoto(),
                    "Kamar " + kl.getKodeKamar() + " · " + kl.getLabelKategori()));
            card.add(btnFoto);
        }
        card.add(Box.createVerticalStrut(8));

        JPanel formRow = new JPanel(new BorderLayout(8, 0));
        formRow.setOpaque(false);
        formRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"baru", "diproses", "selesai"});
        cmbStatus.setSelectedItem(kl.getStatus() != null ? kl.getStatus().toLowerCase() : "baru");

        JTextField txtCatatan = new JTextField(kl.getCatatanAdmin() != null ? kl.getCatatanAdmin() : "");
        txtCatatan.putClientProperty("JTextField.placeholderText", "Catatan penanganan untuk penghuni (opsional)...");

        JButton btnSimpan = UITheme.createPrimaryButton("Simpan");
        btnSimpan.addActionListener(e -> {
            String err = controller.updateStatusKeluhan(
                    kl.getIdKeluhan(),
                    String.valueOf(cmbStatus.getSelectedItem()),
                    txtCatatan.getText());
            if (err == null) {
                JOptionPane.showMessageDialog(this, "Keluhan #" + kl.getIdKeluhan() + " diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
                if (callback != null) callback.onKeluhanUpdated();
            } else {
                JOptionPane.showMessageDialog(this, err, "Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        formRow.add(cmbStatus, BorderLayout.WEST);
        formRow.add(txtCatatan, BorderLayout.CENTER);
        formRow.add(btnSimpan, BorderLayout.EAST);
        card.add(formRow);

        return card;
    }

    private void styleFilter(JButton b, boolean active) {
        b.setBackground(active ? UITheme.TEXT_DARK : UITheme.BG_CARD);
        b.setForeground(active ? Color.WHITE : UITheme.TEXT_DARK);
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

    private String nonEmpty(String s) {
        return (s != null && !s.trim().isEmpty()) ? s : "—";
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
