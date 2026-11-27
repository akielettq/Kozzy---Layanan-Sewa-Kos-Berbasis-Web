package com.kozzy.views;

import com.kozzy.config.UITheme;
import com.kozzy.controllers.KamarController;
import com.kozzy.models.Kamar;
import com.kozzy.utils.ImageHelper;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * BerandaPanel: Hero Showcase Beranda sesuai tampilan Kozzy Web & desktop screenshot,
 * dioptimasi dengan pre-rendered BufferedImage cache agar hover & navigasi bebas lag.
 */
public class BerandaPanel extends JPanel {
    public interface BerandaCallback {
        void onNavigateToKamar(String tipeFilter);
    }

    private final BerandaCallback callback;
    private final KamarController kamarController = new KamarController();

    private static final String[] SLIDE_PATHS = {
            "assets/utama.jpg",
            "assets/samping.jpg",
            "assets/putra.jpg",
            "assets/putri.jpg"
    };
    private final BufferedImage[] slideImages = new BufferedImage[SLIDE_PATHS.length];
    private int currentSlide = 0;
    private Timer carouselTimer;

    private HeroCanvas heroCanvas;
    private final IndicatorDash[] indicatorDashes = new IndicatorDash[SLIDE_PATHS.length];
    private JLabel lblRoomCount;
    private JLabel lblRoomSubtitle;
    private JPanel bubbleCard;

    public BerandaPanel(BerandaCallback callback) {
        this.callback = callback;
        setLayout(new BorderLayout(0, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 16, 20));

        loadSlides();
        initUI();
        initCarouselTimer();
    }

    private void loadSlides() {
        for (int i = 0; i < SLIDE_PATHS.length; i++) {
            slideImages[i] = ImageHelper.loadBuffered(SLIDE_PATHS[i]);
        }
    }

    private void initCarouselTimer() {
        carouselTimer = new Timer(6000, e -> {
            currentSlide = (currentSlide + 1) % SLIDE_PATHS.length;
            updateSlideView();
        });
    }

    public void setHeroActive(boolean active) {
        if (carouselTimer == null) return;
        if (active && !carouselTimer.isRunning()) {
            carouselTimer.start();
        } else if (!active && carouselTimer.isRunning()) {
            carouselTimer.stop();
        }
    }

    private void updateSlideView() {
        for (int i = 0; i < indicatorDashes.length; i++) {
            if (indicatorDashes[i] != null) {
                indicatorDashes[i].setActive(i == currentSlide);
            }
        }
        if (heroCanvas != null) {
            heroCanvas.repaint();
        }
    }

    private void setSlide(int idx) {
        if (idx >= 0 && idx < SLIDE_PATHS.length) {
            currentSlide = idx;
            updateSlideView();
            if (carouselTimer != null && carouselTimer.isRunning()) carouselTimer.restart();
        }
    }

    private void prevSlide() {
        currentSlide = (currentSlide - 1 + SLIDE_PATHS.length) % SLIDE_PATHS.length;
        updateSlideView();
        if (carouselTimer != null && carouselTimer.isRunning()) carouselTimer.restart();
    }

    private void nextSlide() {
        currentSlide = (currentSlide + 1) % SLIDE_PATHS.length;
        updateSlideView();
        if (carouselTimer != null && carouselTimer.isRunning()) carouselTimer.restart();
    }

    private void initUI() {
        // 1. Header Bar Atas (kozzy. di kiri + shortcut Putra/Putri & tombol Lihat Kamar di kanan)
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);
        headerBar.setBorder(BorderFactory.createEmptyBorder(2, 6, 8, 6));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        brandBox.setOpaque(false);
        JLabel lblLogoText = new JLabel("kozzy");
        lblLogoText.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblLogoText.setForeground(new Color(0x3B, 0x2A, 0x68));
        brandBox.add(lblLogoText);
        JLabel lblLogoDot = new JLabel(".");
        lblLogoDot.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogoDot.setForeground(UITheme.ACCENT);
        brandBox.add(lblLogoDot);
        headerBar.add(brandBox, BorderLayout.WEST);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        JButton btnPutra = UITheme.createSecondaryButton("Kos Putra");
        btnPutra.addActionListener(e -> {
            if (callback != null) callback.onNavigateToKamar("putra");
        });
        JButton btnPutri = UITheme.createSecondaryButton("Kos Putri");
        btnPutri.addActionListener(e -> {
            if (callback != null) callback.onNavigateToKamar("putri");
        });
        JButton btnLihatKamar = createPillHeaderButton("Lihat Kamar");
        btnLihatKamar.addActionListener(e -> {
            if (callback != null) callback.onNavigateToKamar("semua");
        });

        rightActions.add(btnPutra);
        rightActions.add(btnPutri);
        rightActions.add(btnLihatKamar);
        headerBar.add(rightActions, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // 2. Hero Showcase Canvas
        heroCanvas = new HeroCanvas();
        heroCanvas.setLayout(new BorderLayout());
        heroCanvas.setBorder(BorderFactory.createEmptyBorder(18, 16, 22, 16));

        // Indikator Slide Atas
        JPanel indicatorRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        indicatorRow.setOpaque(false);
        for (int i = 0; i < SLIDE_PATHS.length; i++) {
            final int idx = i;
            indicatorDashes[i] = new IndicatorDash(i == currentSlide);
            indicatorDashes[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { setSlide(idx); }
            });
            indicatorRow.add(indicatorDashes[i]);
        }
        heroCanvas.add(indicatorRow, BorderLayout.NORTH);

        // Tengah: Panah Kiri/Kanan + Headline
        JPanel centerContainer = new JPanel(new BorderLayout(14, 0));
        centerContainer.setOpaque(false);

        JPanel prevBox = new JPanel(new GridBagLayout());
        prevBox.setOpaque(false);
        ArrowButton btnPrev = new ArrowButton(false);
        btnPrev.addActionListener(e -> prevSlide());
        prevBox.add(btnPrev);
        centerContainer.add(prevBox, BorderLayout.WEST);

        JPanel headlinePanel = new JPanel();
        headlinePanel.setLayout(new BoxLayout(headlinePanel, BoxLayout.Y_AXIS));
        headlinePanel.setOpaque(false);
        headlinePanel.setBorder(BorderFactory.createEmptyBorder(48, 12, 0, 0));

        JLabel lblExclusive = new JLabel("Exclusive");
        lblExclusive.setFont(new Font("Segoe UI", Font.PLAIN, 30));
        lblExclusive.setForeground(new Color(255, 255, 255, 245));
        lblExclusive.setAlignmentX(Component.LEFT_ALIGNMENT);
        headlinePanel.add(lblExclusive);
        headlinePanel.add(Box.createVerticalStrut(2));

        JLabel lblKost = new JLabel("Kost Putra & Putri");
        lblKost.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblKost.setForeground(Color.WHITE);
        lblKost.setAlignmentX(Component.LEFT_ALIGNMENT);
        headlinePanel.add(lblKost);
        headlinePanel.add(Box.createVerticalStrut(12));

        JLabel lblDesc = new JLabel("<html><body style='width: 470px; line-height: 1.45; color: #F0F0F0;'>"
                + "Nikmati hunian nyaman, aman, dan bebas repot dengan fasilitas lengkap di lokasi strategis Pekanbaru."
                + "</body></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        headlinePanel.add(lblDesc);

        centerContainer.add(headlinePanel, BorderLayout.CENTER);

        JPanel nextBox = new JPanel(new GridBagLayout());
        nextBox.setOpaque(false);
        ArrowButton btnNext = new ArrowButton(true);
        btnNext.addActionListener(e -> nextSlide());
        nextBox.add(btnNext);
        centerContainer.add(nextBox, BorderLayout.EAST);

        heroCanvas.add(centerContainer, BorderLayout.CENTER);

        // Bawah: Kiri = Badge Kamar Tersedia, Kanan = WhatsApp Bubble
        JPanel bottomRow = new JPanel(new BorderLayout(20, 0));
        bottomRow.setOpaque(false);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        bottomRow.add(createAvailableRoomBadge(), BorderLayout.WEST);
        bottomRow.add(createWhatsAppWidget(), BorderLayout.EAST);

        heroCanvas.add(bottomRow, BorderLayout.SOUTH);
        add(heroCanvas, BorderLayout.CENTER);
    }

    private JButton createPillHeaderButton(String text) {
        JButton btn = new JButton(text) {
            private boolean hover = false;
            {
                setFont(new Font("Segoe UI", Font.BOLD, 13));
                setForeground(new Color(0x4A, 0x36, 0x7B));
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(7, 20, 7, 20));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(hover ? new Color(0xEE, 0xEA, 0xF8) : Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
                g2.setColor(new Color(0x5E, 0x48, 0x93));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    private JPanel createAvailableRoomBadge() {
        JPanel badge = new JPanel(new BorderLayout(12, 0)) {
            private boolean hover = false;
            {
                setOpaque(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 20));
                setPreferredSize(new Dimension(390, 60));
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                    @Override public void mouseClicked(MouseEvent e) {
                        if (callback != null) callback.onNavigateToKamar("semua");
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(hover ? new Color(0, 0, 0, 165) : new Color(0, 0, 0, 125));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(new Color(255, 255, 255, hover ? 130 : 80));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        JPanel numBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        numBox.setOpaque(false);
        JPanel greenDot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x25, 0xD3, 0x66));
                g2.fillOval(0, 4, 10, 10);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() { return new Dimension(10, 18); }
        };
        greenDot.setOpaque(false);
        numBox.add(greenDot);

        lblRoomCount = new JLabel("0");
        lblRoomCount.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblRoomCount.setForeground(Color.WHITE);
        numBox.add(lblRoomCount);
        badge.add(numBox, BorderLayout.WEST);

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 2));
        textBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Kamar Tersedia Siap Huni");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(Color.WHITE);
        textBox.add(lblTitle);

        lblRoomSubtitle = new JLabel("Memuat ketersediaan kamar...");
        lblRoomSubtitle.setFont(UITheme.FONT_SMALL);
        lblRoomSubtitle.setForeground(new Color(0xDD, 0xDD, 0xDD));
        textBox.add(lblRoomSubtitle);
        badge.add(textBox, BorderLayout.CENTER);

        return badge;
    }

    private JPanel createWhatsAppWidget() {
        JPanel widget = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        widget.setOpaque(false);

        bubbleCard = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bubbleCard.setOpaque(false);
        bubbleCard.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));

        JPanel bubbleText = new JPanel(new GridLayout(3, 1, 0, 1));
        bubbleText.setOpaque(false);
        JLabel lblHi = new JLabel("Hai! Ada pertanyaan seputar kamar Kozzy?");
        lblHi.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblHi.setForeground(UITheme.TEXT_DARK);
        bubbleText.add(lblHi);

        JLabel lblSub = new JLabel("Hubungi tim pengelola kami via WhatsApp sekarang!");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblSub.setForeground(UITheme.TEXT_MUTED);
        bubbleText.add(lblSub);

        JLabel lblHours = new JLabel("Jam operasional: 08.00 - 22.00 WIB");
        lblHours.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblHours.setForeground(UITheme.PRIMARY);
        bubbleText.add(lblHours);

        bubbleCard.add(bubbleText, BorderLayout.CENTER);

        JButton btnClose = new JButton("×");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClose.setForeground(UITheme.TEXT_MUTED);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> bubbleCard.setVisible(false));
        bubbleCard.add(btnClose, BorderLayout.EAST);

        widget.add(bubbleCard);

        JButton btnWa = new JButton() {
            private boolean hover = false;
            {
                setPreferredSize(new Dimension(50, 50));
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText("Hubungi Pengelola Kozzy via WhatsApp");
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int d = Math.min(w, h) - 4;
                int x = (w - d) / 2, y = (h - d) / 2;

                Color waColor = hover ? new Color(0x1E, 0xBE, 0x5D) : new Color(0x25, 0xD3, 0x66);
                g2.setColor(waColor);
                g2.fillOval(x, y, d, d);

                int cx = w / 2, cy = h / 2, r = d / 2 - 9;
                g2.setColor(Color.WHITE);
                Area bubble = new Area(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
                Path2D tail = new Path2D.Float();
                tail.moveTo(cx - r * 0.7f, cy + r * 0.5f);
                tail.lineTo(cx - r * 0.95f, cy + r * 1.0f);
                tail.lineTo(cx - r * 0.25f, cy + r * 0.8f);
                tail.closePath();
                bubble.add(new Area(tail));
                g2.fill(bubble);

                g2.setColor(waColor);
                Path2D phone = new Path2D.Float();
                phone.moveTo(cx - 4, cy - 3);
                phone.curveTo(cx - 2, cy - 6, cx + 2, cy - 6, cx + 4, cy - 3);
                phone.lineTo(cx + 3, cy - 1);
                phone.curveTo(cx + 1, cy - 2, cx - 2, cy + 1, cx - 1, cy + 3);
                phone.lineTo(cx - 3, cy + 4);
                phone.curveTo(cx - 6, cy + 2, cx - 6, cy - 2, cx - 4, cy - 3);
                phone.closePath();
                g2.fill(phone);
                g2.dispose();
            }
        };
        btnWa.addActionListener(e -> showWhatsAppDialog());
        widget.add(btnWa);
        return widget;
    }

    private void showWhatsAppDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Hubungi Pengelola Kozzy", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(440, 300);
        dlg.setLocationRelativeTo(owner);
        dlg.getContentPane().setBackground(UITheme.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel lblTitle = new JLabel("Hubungi Pengelola Kozzy");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(lblTitle);

        JLabel lblSub = new JLabel("Layanan informasi, survei lokasi, & reservasi kamar");
        lblSub.setFont(UITheme.FONT_SMALL);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(lblSub);
        content.add(Box.createVerticalStrut(16));

        JPanel phoneCard = UITheme.createCardPanel(14);
        phoneCard.setBackground(UITheme.BG_KARTU);
        phoneCard.setLayout(new BoxLayout(phoneCard, BoxLayout.Y_AXIS));
        phoneCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        final String phoneNum = "0896-6132-7050";
        JLabel lblNum = new JLabel(phoneNum);
        lblNum.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblNum.setForeground(UITheme.PRIMARY);
        lblNum.setAlignmentX(Component.CENTER_ALIGNMENT);
        phoneCard.add(lblNum);
        phoneCard.add(Box.createVerticalStrut(10));

        JButton btnCopy = UITheme.createPrimaryButton("Salin Nomor WhatsApp");
        btnCopy.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCopy.addActionListener(ev -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection("089661327050"), null);
            btnCopy.setText("Nomor Berhasil Disalin!");
        });
        phoneCard.add(btnCopy);
        content.add(phoneCard);
        content.add(Box.createVerticalStrut(12));

        JLabel lblInfo = new JLabel("Jl. Bangau Perkasa, Pekanbaru · 08.00 - 22.00 WIB");
        lblInfo.setFont(UITheme.FONT_SMALL);
        lblInfo.setForeground(UITheme.TEXT_MUTED);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(lblInfo);

        dlg.add(content, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    public void refreshData() {
        List<Kamar> all = kamarController.getAllKamar();
        int total = all.size();
        int tersedia = 0;
        for (Kamar k : all) {
            if (k.isTersedia()) tersedia++;
        }
        lblRoomCount.setText(String.valueOf(tersedia));
        lblRoomSubtitle.setText(tersedia + " dari " + total + " kamar siap huni • Klik untuk lihat");
    }

    /**
     * HeroCanvas dengan pre-rendered BufferedImage cache:
     * hanya menggambar ulang gradient & scaling saat ukuran berubah atau slide berganti.
     */
    private class HeroCanvas extends JPanel {
        private BufferedImage cachedBuffer;
        private int cachedW = -1;
        private int cachedH = -1;
        private int cachedSlide = -1;

        public HeroCanvas() {
            setOpaque(false);
        }

        private void ensureBuffer(int w, int h) {
            if (cachedBuffer != null && cachedW == w && cachedH == h && cachedSlide == currentSlide) {
                return;
            }
            cachedW = w;
            cachedH = h;
            cachedSlide = currentSlide;

            BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = buf.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            int corner = 20;
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, corner, corner));

            BufferedImage img = slideImages[currentSlide];
            if (img != null) {
                double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
                int drawW = (int) Math.ceil(img.getWidth() * scale);
                int drawH = (int) Math.ceil(img.getHeight() * scale);
                g2.drawImage(img, (w - drawW) / 2, (h - drawH) / 2, drawW, drawH, null);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(0x3B, 0x48, 0x40), w, h, UITheme.SIDEBAR_BG));
                g2.fillRect(0, 0, w, h);
            }

            g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 155), (int) (w * 0.70), 0, new Color(0, 0, 0, 20)));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new GradientPaint(0, (int) (h * 0.45), new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 170)));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 85), 0, 65, new Color(0, 0, 0, 0)));
            g2.fillRect(0, 0, w, 65);

            g2.setColor(new Color(255, 255, 255, 50));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, corner, corner);
            g2.dispose();
            cachedBuffer = buf;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            ensureBuffer(w, h);
            g.drawImage(cachedBuffer, 0, 0, null);
        }
    }

    private static class IndicatorDash extends JComponent {
        private boolean active;
        private boolean hover = false;

        public IndicatorDash(boolean active) {
            this.active = active;
            setPreferredSize(new Dimension(36, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int barH = active ? 4 : 3;
            g2.setColor(active ? Color.WHITE : (hover ? new Color(255, 255, 255, 210) : new Color(255, 255, 255, 110)));
            g2.fillRoundRect(2, (h - barH) / 2, w - 4, barH, 2, 2);
            g2.dispose();
        }
    }

    private static class ArrowButton extends JButton {
        private final boolean isNext;
        private boolean hover = false;

        public ArrowButton(boolean isNext) {
            this.isNext = isNext;
            setPreferredSize(new Dimension(38, 38));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(hover ? new Color(0, 0, 0, 145) : new Color(0, 0, 0, 80));
            g2.fillOval(1, 1, w - 2, h - 2);
            g2.setColor(new Color(255, 255, 255, hover ? 160 : 80));
            g2.drawOval(1, 1, w - 2, h - 2);

            float cx = w / 2.0f, cy = h / 2.0f;
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D chevron = new Path2D.Float();
            if (isNext) {
                chevron.moveTo(cx - 2.5f, cy - 6f);
                chevron.lineTo(cx + 3.0f, cy);
                chevron.lineTo(cx - 2.5f, cy + 6f);
            } else {
                chevron.moveTo(cx + 2.5f, cy - 6f);
                chevron.lineTo(cx - 3.0f, cy);
                chevron.lineTo(cx + 2.5f, cy + 6f);
            }
            g2.draw(chevron);
            g2.dispose();
        }
    }
}
