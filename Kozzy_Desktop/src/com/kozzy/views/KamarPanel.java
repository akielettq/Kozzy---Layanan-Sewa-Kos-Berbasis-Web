package com.kozzy.views;

import com.kozzy.config.SessionManager;
import com.kozzy.config.UITheme;
import com.kozzy.controllers.BookingController;
import com.kozzy.controllers.KamarController;
import com.kozzy.models.Kamar;
import com.kozzy.models.Pengguna;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * KamarPanel: Katalog 40 kamar selaras dengan Kozzy_PHP/kamar.php
 * (filter tipe, status, urutkan kode/termurah/termahal, pencarian, tingkat kamar, & validasi booking).
 */
public class KamarPanel extends JPanel {
    public interface KamarCallback {
        void onBookingRequested(Kamar kamar);
        void onLoginRequested();
        void onLengkapiProfilRequested();
    }

    private final KamarCallback callback;
    private final KamarController controller = new KamarController();
    private final BookingController bookingController = new BookingController();
    private List<Kamar> cachedRooms = new ArrayList<>();

    private String currentTipe = "semua";
    private boolean hanyaTersedia = false;
    private String currentUrut = "kode";

    private JButton btnTipeSemua, btnTipePutra, btnTipePutri;
    private JButton btnStatusSemua, btnStatusTersedia;
    private JComboBox<String> cmbUrut;
    private JTextField txtSearch;
    private JButton btnReset;
    private JLabel lblCount;
    private JPanel cardsGrid;
    private JScrollPane scrollPane;

    public KamarPanel(KamarCallback callback) {
        this.callback = callback;
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        initUI();
    }

    private void initUI() {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("Pilih Kamarmu");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_DARK);
        titleBox.add(lblTitle);

        JLabel lblSub = new JLabel("Klik Detail untuk melihat fasilitas lengkap, tingkat kamar, dan ketersediaan.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(lblSub);
        titleRow.add(titleBox, BorderLayout.WEST);

        lblCount = new JLabel("Menampilkan 0 kamar");
        lblCount.setFont(UITheme.FONT_BODY_BOLD);
        lblCount.setForeground(UITheme.PRIMARY);
        titleRow.add(lblCount, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);

        // Panel Filter & Urutan
        JPanel filterPanel = UITheme.createCardPanel(10);
        filterPanel.setBackground(UITheme.BG_KARTU);
        filterPanel.setLayout(new GridLayout(2, 1, 0, 8));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row1.setOpaque(false);
        row1.add(new JLabel("Tipe:"));
        btnTipeSemua = createTipeBtn("Semua", "semua");
        btnTipePutra = createTipeBtn("Putra", "putra");
        btnTipePutri = createTipeBtn("Putri", "putri");
        row1.add(btnTipeSemua);
        row1.add(btnTipePutra);
        row1.add(btnTipePutri);

        row1.add(Box.createHorizontalStrut(12));
        row1.add(new JLabel("Status:"));
        btnStatusSemua = UITheme.createSecondaryButton("Semua");
        btnStatusSemua.addActionListener(e -> { hanyaTersedia = false; updateFilterStyles(); renderFilteredCards(); });
        btnStatusTersedia = UITheme.createSecondaryButton("Hanya yang tersedia");
        btnStatusTersedia.addActionListener(e -> { hanyaTersedia = true; updateFilterStyles(); renderFilteredCards(); });
        row1.add(btnStatusSemua);
        row1.add(btnStatusTersedia);
        filterPanel.add(row1);

        JPanel row2 = new JPanel(new BorderLayout(10, 0));
        row2.setOpaque(false);

        JPanel leftSort = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftSort.setOpaque(false);
        leftSort.add(new JLabel("Urutkan:"));
        cmbUrut = new JComboBox<>(new String[]{"Nomor kamar", "Harga: termurah ke termahal", "Harga: termahal ke termurah"});
        cmbUrut.addActionListener(e -> {
            int idx = cmbUrut.getSelectedIndex();
            currentUrut = (idx == 1) ? "termurah" : (idx == 2 ? "termahal" : "kode");
            updateFilterStyles();
            renderFilteredCards();
        });
        leftSort.add(cmbUrut);

        btnReset = UITheme.createSecondaryButton("Reset filter");
        btnReset.addActionListener(e -> resetFilters());
        leftSort.add(btnReset);
        row2.add(leftSort, BorderLayout.WEST);

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightSearch.setOpaque(false);
        rightSearch.add(new JLabel("Cari:"));
        txtSearch = new JTextField(18);
        txtSearch.putClientProperty("JTextField.placeholderText", "Kode, VIP/Deluxe, fasilitas...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderFilteredCards(); }
            @Override public void removeUpdate(DocumentEvent e) { renderFilteredCards(); }
            @Override public void changedUpdate(DocumentEvent e) { renderFilteredCards(); }
        });
        rightSearch.add(txtSearch);
        row2.add(rightSearch, BorderLayout.EAST);

        filterPanel.add(row2);
        top.add(filterPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Grid 3 Kolom
        cardsGrid = new JPanel(new GridLayout(0, 3, 14, 14));
        cardsGrid.setOpaque(false);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(cardsGrid, BorderLayout.NORTH);

        scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(UITheme.BG_MAIN);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        updateFilterStyles();
    }

    private JButton createTipeBtn(String label, String tipe) {
        JButton btn = UITheme.createSecondaryButton(label);
        btn.addActionListener(e -> {
            currentTipe = tipe;
            updateFilterStyles();
            renderFilteredCards();
        });
        return btn;
    }

    private void updateFilterStyles() {
        styleBtn(btnTipeSemua, "semua".equals(currentTipe));
        styleBtn(btnTipePutra, "putra".equals(currentTipe));
        styleBtn(btnTipePutri, "putri".equals(currentTipe));
        styleBtn(btnStatusSemua, !hanyaTersedia);
        styleBtn(btnStatusTersedia, hanyaTersedia);
        btnReset.setVisible(!"semua".equals(currentTipe) || hanyaTersedia || !"kode".equals(currentUrut) || !txtSearch.getText().trim().isEmpty());
    }

    private void styleBtn(JButton btn, boolean active) {
        btn.setBackground(active ? UITheme.TEXT_DARK : UITheme.BG_CARD);
        btn.setForeground(active ? Color.WHITE : UITheme.TEXT_DARK);
    }

    public void setTipeFilter(String tipe) {
        if ("putra".equalsIgnoreCase(tipe) || "putri".equalsIgnoreCase(tipe)) {
            this.currentTipe = tipe.toLowerCase();
        } else {
            this.currentTipe = "semua";
        }
        updateFilterStyles();
        refreshData();
    }

    private void resetFilters() {
        currentTipe = "semua";
        hanyaTersedia = false;
        currentUrut = "kode";
        cmbUrut.setSelectedIndex(0);
        txtSearch.setText("");
        updateFilterStyles();
        renderFilteredCards();
    }

    public void refreshData() {
        cachedRooms = controller.getAllKamar();
        renderFilteredCards();
    }

    private void renderFilteredCards() {
        List<Kamar> filtered = controller.filterAndSortKamar(
                cachedRooms, currentTipe, hanyaTersedia, currentUrut, txtSearch.getText());
        cardsGrid.removeAll();

        int tersediaCount = 0;
        int pendingCount = 0;
        for (Kamar k : filtered) {
            if ("tersedia".equalsIgnoreCase(k.getStatus())) {
                if (k.isAdaPending()) pendingCount++;
                else tersediaCount++;
            }
        }
        lblCount.setText("Menampilkan " + filtered.size() + " kamar · " + tersediaCount + " tersedia"
                + (pendingCount > 0 ? " · " + pendingCount + " menunggu verifikasi" : ""));

        if (filtered.isEmpty()) {
            JPanel empty = UITheme.createCardPanel(24);
            empty.setLayout(new BorderLayout());
            JLabel lbl = new JLabel("Belum ada kamar yang cocok dengan filter ini.", SwingConstants.CENTER);
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_MUTED);
            empty.add(lbl, BorderLayout.CENTER);
            cardsGrid.add(empty);
        } else {
            for (Kamar k : filtered) {
                cardsGrid.add(createRoomCard(k));
            }
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private JPanel createRoomCard(Kamar kamar) {
        JPanel card = UITheme.createCardPanel(12);
        if ("terisi".equalsIgnoreCase(kamar.getStatus())) {
            card.setBackground(new Color(0xF6, 0xF3, 0xEC));
        }
        card.setLayout(new BorderLayout(0, 8));

        // Foto + Tingkat Kamar
        JPanel photoBox = new JPanel(new BorderLayout());
        photoBox.setOpaque(false);
        JLabel lblPhoto = new JLabel(ImageHelper.getScaledIcon("assets/kamar/" + kamar.getKodeKamar() + ".jpg", 250, 130));
        lblPhoto.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        photoBox.add(lblPhoto, BorderLayout.CENTER);
        card.add(photoBox, BorderLayout.NORTH);

        // Info Kamar
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel topRow = new JPanel(new BorderLayout(4, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kodeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        kodeWrap.setOpaque(false);
        JLabel lblKode = new JLabel(kamar.getKodeKamar());
        lblKode.setFont(UITheme.FONT_TITLE);
        lblKode.setForeground(UITheme.TEXT_DARK);
        kodeWrap.add(lblKode);
        kodeWrap.add(UITheme.createStatusBadge(kamar.getTingkat()));
        topRow.add(kodeWrap, BorderLayout.WEST);

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(UITheme.createStatusBadge(kamar.getTipe()));
        String statusText = kamar.isAdaPending() ? "Menunggu verifikasi" : kamar.getStatus();
        badgeWrap.add(UITheme.createStatusBadge(statusText));
        topRow.add(badgeWrap, BorderLayout.EAST);

        info.add(topRow);
        info.add(Box.createVerticalStrut(6));

        JLabel lblHarga = new JLabel(kamar.formatRupiah());
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHarga.setForeground(UITheme.PRIMARY);
        lblHarga.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(lblHarga);
        info.add(Box.createVerticalStrut(4));

        String desk = kamar.getDeskripsi() != null ? kamar.getDeskripsi() : "";
        if (desk.length() > 64) desk = desk.substring(0, 61) + "...";
        JLabel lblDesk = new JLabel("<html><body style='width:225px;'>" + escapeHtml(desk) + "</body></html>");
        lblDesk.setFont(UITheme.FONT_SMALL);
        lblDesk.setForeground(UITheme.TEXT_MUTED);
        lblDesk.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(lblDesk);
        info.add(Box.createVerticalStrut(6));

        // Tag Fasilitas Singkat
        List<String> tags = kamar.getTagFasilitas();
        String tagText = tags.isEmpty() ? "Fasilitas standar" : String.join(" · ", tags.subList(0, Math.min(3, tags.size())));
        int sisa = Math.max(0, (kamar.getFasilitas() != null ? kamar.getFasilitas().size() : 0) - Math.min(3, tags.size()));
        if (sisa > 0) tagText += " (+" + sisa + " lainnya)";
        JLabel lblTags = new JLabel(tagText);
        lblTags.setFont(UITheme.FONT_SMALL);
        lblTags.setForeground(UITheme.TEXT_DARK);
        lblTags.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(lblTags);

        card.add(info, BorderLayout.CENTER);

        // Tombol Aksi
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);

        JButton btnDetail = UITheme.createSecondaryButton("Detail");
        btnDetail.addActionListener(e -> showRoomDetailDialog(kamar));

        JButton btnBooking = createCardBookingButton(kamar);
        actions.add(btnDetail);
        actions.add(btnBooking);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JButton createCardBookingButton(Kamar kamar) {
        Pengguna user = SessionManager.getInstance().getCurrentUser();
        JButton btn = UITheme.createTeraButton("Booking");

        if (user != null && user.isAdmin()) {
            btn.setText("Admin View");
            btn.setEnabled(false);
            btn.setToolTipText("Akun admin hanya meninjau detail kamar");
        } else if ("terisi".equalsIgnoreCase(kamar.getStatus())) {
            btn.setText("Terisi");
            btn.setEnabled(false);
        } else if ("pemeliharaan".equalsIgnoreCase(kamar.getStatus())) {
            btn.setText("Perbaikan");
            btn.setEnabled(false);
        } else if (kamar.isAdaPending()) {
            btn.setText(user != null && kamar.getPendingUserId() == user.getIdPengguna() ? "Diproses" : "Menunggu");
            btn.setEnabled(false);
        } else if (user == null) {
            btn.setText("Masuk & Booking");
            btn.addActionListener(e -> {
                if (callback != null) callback.onLoginRequested();
            });
        } else if (user.getTipeKosSesuai() != null && !user.getTipeKosSesuai().equalsIgnoreCase(kamar.getTipe())) {
            btn.setText("Khusus " + capitalize(kamar.getTipe()));
            btn.setEnabled(false);
            btn.setToolTipText("Akun " + user.getLabelJenisKelamin() + " hanya bisa memesan Kos " + capitalize(user.getTipeKosSesuai()));
        } else {
            btn.addActionListener(e -> handleBookingClick(kamar));
        }
        return btn;
    }

    private void handleBookingClick(Kamar kamar) {
        Pengguna user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            if (callback != null) callback.onLoginRequested();
            return;
        }
        String err = bookingController.validasiKelayakanBooking(user, kamar);
        if ("LENGKAPI_DATA_DIRI".equals(err)) {
            int opt = JOptionPane.showConfirmDialog(
                    this,
                    "Lengkapi data diri terlebih dahulu (jenis kelamin, asal daerah, dan kontak wali) di halaman Profil sebelum booking kamar.\nBuka halaman Profil sekarang?",
                    "Lengkapi Data Diri",
                    JOptionPane.YES_NO_OPTION
            );
            if (opt == JOptionPane.YES_OPTION && callback != null) {
                callback.onLengkapiProfilRequested();
            }
            return;
        }
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Informasi Booking", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (callback != null) callback.onBookingRequested(kamar);
    }

    private void showRoomDetailDialog(Kamar kamar) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Detail Kamar " + kamar.getKodeKamar(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(540, 620);
        dlg.setLocationRelativeTo(owner);
        dlg.getContentPane().setBackground(UITheme.BG_MAIN);
        dlg.setLayout(new BorderLayout(0, 10));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JLabel lblPhoto = new JLabel(ImageHelper.getScaledIcon("assets/kamar/" + kamar.getKodeKamar() + ".jpg", 480, 225));
        lblPhoto.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        lblPhoto.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblPhoto);
        body.add(Box.createVerticalStrut(12));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblKode = new JLabel("Kamar " + kamar.getKodeKamar());
        lblKode.setFont(UITheme.FONT_HEADER);
        titleRow.add(lblKode);
        titleRow.add(UITheme.createStatusBadge(kamar.getTingkat()));
        titleRow.add(UITheme.createStatusBadge(kamar.getTipe()));
        titleRow.add(UITheme.createStatusBadge(kamar.isAdaPending() ? "Menunggu verifikasi" : kamar.getStatus()));
        body.add(titleRow);
        body.add(Box.createVerticalStrut(6));

        JLabel lblHarga = new JLabel(kamar.formatRupiah());
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHarga.setForeground(UITheme.PRIMARY);
        lblHarga.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblHarga);

        if ("terisi".equalsIgnoreCase(kamar.getStatus()) && kamar.getTerisiHingga() != null) {
            JLabel lblTerisi = new JLabel("Kosong mulai: " + UITheme.formatTanggal(kamar.getTerisiHingga()));
            lblTerisi.setFont(UITheme.FONT_SMALL);
            lblTerisi.setForeground(UITheme.ACCENT);
            lblTerisi.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(lblTerisi);
        }
        body.add(Box.createVerticalStrut(10));

        JTextArea txtDesc = new JTextArea(kamar.getDeskripsi() != null ? kamar.getDeskripsi() : "-");
        txtDesc.setFont(UITheme.FONT_BODY);
        txtDesc.setForeground(UITheme.TEXT_MUTED);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setOpaque(false);
        txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(txtDesc);
        body.add(Box.createVerticalStrut(10));

        JLabel lblFasTitle = new JLabel("Fasilitas Kamar:");
        lblFasTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblFasTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblFasTitle);
        body.add(Box.createVerticalStrut(6));

        JPanel fasGrid = new JPanel(new GridLayout(0, 2, 6, 4));
        fasGrid.setOpaque(false);
        fasGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (kamar.getFasilitas() != null) {
            for (String f : kamar.getFasilitas()) {
                JLabel item = new JLabel("• " + f);
                item.setFont(UITheme.FONT_BODY);
                fasGrid.add(item);
            }
        }
        body.add(fasGrid);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG_MAIN);
        dlg.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        JButton btnTutup = UITheme.createSecondaryButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());

        JButton btnBook = createCardBookingButton(kamar);
        if (btnBook.isEnabled()) {
            btnBook.addActionListener(e -> dlg.dispose());
        }

        footer.add(btnTutup);
        footer.add(btnBook);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
