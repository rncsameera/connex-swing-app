package frontend;

import backend.SchoolDatabase;
import backend.Parent;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.Random;
import java.util.UUID;

public class ConnexGUI {
    private final SchoolDatabase db;
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel cards;
    private String currentParentId = null;
    private String currentCaptcha;

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";

    private static final Color PRIMARY = new Color(136, 192, 108);
    private static final Color PRIMARY_LIGHT = new Color(175, 219, 151);
    private static final Color BG = new Color(240, 255, 240);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_DARK = new Color(40, 60, 40);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font SUB_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public ConnexGUI(SchoolDatabase db) {
        this.db = db;
        SwingUtilities.invokeLater(this::createAndShowGUI);
    }

    public static String generateUniqueIdStatic(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static JButton styledButtonStatic(String text) {
        JButton b = new JButton(text);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        return b;
    }

    private void createAndShowGUI() {
        frame = new JFrame("Connex School Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(BG);

        cards.add(buildLandingPanel(), "Landing");
        cards.add(buildLoginPanel(), "Login");
        cards.add(buildRegisterPanel(), "Register");

        frame.setContentPane(cards);
        frame.setVisible(true);
    }

    // Switch to Admin Dashboard
    private void showAdminDashboard() {
        AdminDashBoard adminPanel = new AdminDashBoard(db, this::showLoginPanel);
        cards.removeAll();
        cards.add(adminPanel, "AdminDashboard");
        cards.revalidate();
        cards.repaint();
        cardLayout.show(cards, "AdminDashboard");
    }

    // Switch to Parent Dashboard
    private void showParentDashboard() {
        ParentDashBoard parentPanel = new ParentDashBoard(db, currentParentId, this::showLoginPanel);
        cards.removeAll();
        cards.add(parentPanel, "ParentDashboard");
        cards.revalidate();
        cards.repaint();
        cardLayout.show(cards, "ParentDashboard");
    }

    // Show Login panel (used on logout etc.)
    private void showLoginPanel() {
        cards.removeAll();
        cards.add(buildLoginPanel(), "Login");
        cards.revalidate();
        cards.repaint();
        cardLayout.show(cards, "Login");
    }

    private JPanel cardContainer(JComponent content) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG);
        p.add(content);
        return p;
    }

    private JPanel titledCard(String titleText, JComponent inner) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(new LineBorder(PRIMARY_LIGHT, 1), new EmptyBorder(16, 16, 16, 16)));
        JLabel title = new JLabel(titleText);
        title.setFont(TITLE_FONT.deriveFont(22f));
        title.setForeground(PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(title, BorderLayout.NORTH);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private void setLabelStyle(JLabel l) {
        l.setFont(SUB_FONT.deriveFont(15f));
        l.setForeground(TEXT_DARK);
    }

    private JPanel buildLandingPanel() {
        JPanel content = new JPanel(new BorderLayout());
        content.setPreferredSize(new Dimension(960, 600));
        content.setBackground(CARD_BG);

        JPanel header = new GradientHeader("Connex — Parent & School Portal");
        content.add(header, BorderLayout.NORTH);

        JPanel centerContent = new JPanel(new FlowLayout(FlowLayout.CENTER, 70, 40));
        centerContent.setBackground(CARD_BG);
        centerContent.setBorder(new EmptyBorder(36, 36, 36, 36));

        JLabel imagePlaceholder = new JLabel(loadImageIconStatic("/resources/aa99fa1e-be1e-468e-b99f-27fe13fb8012.png", 320, 320));
        imagePlaceholder.setBorder(new LineBorder(PRIMARY_LIGHT));
        imagePlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        imagePlaceholder.setVerticalAlignment(SwingConstants.CENTER);
        centerContent.add(imagePlaceholder);

        JTextArea desc = new JTextArea(
            "Welcome to Connex — the lightweight school management portal.\n\n" +
            "Easily track your child's progress, view announcements, and contact the school.\n\n" +
            "Please sign in or register to begin."
        );
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setFont(TITLE_FONT.deriveFont(Font.PLAIN, 18));
        desc.setForeground(TEXT_DARK);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setPreferredSize(new Dimension(420, 260));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 14));
        actions.setBackground(CARD_BG);
        JButton login = styledButtonStatic("Login");
        JButton register = styledButtonStatic("Register (Parent)");
        login.addActionListener(e -> showLoginPanel());
        register.addActionListener(e -> {
            cards.removeAll();
            cards.add(buildRegisterPanel(), "Register");
            cards.revalidate();
            cards.repaint();
            cardLayout.show(cards, "Register");
        });
        actions.add(login);
        actions.add(register);

        JPanel textActionPanel = new JPanel(new BorderLayout(0, 24));
        textActionPanel.setBackground(CARD_BG);
        textActionPanel.add(desc, BorderLayout.CENTER);
        textActionPanel.add(actions, BorderLayout.SOUTH);

        centerContent.add(textActionPanel);
        content.add(centerContent, BorderLayout.CENTER);

        return cardContainer(content);
    }

    private JPanel buildLoginPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setPreferredSize(new Dimension(800, 440));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,14,12,14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sign In");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(PRIMARY);

        JLabel roleLabel = new JLabel("Login as:");
        setLabelStyle(roleLabel);
        String[] roles = {"Parent", "School (Admin)"};
        JComboBox<String> roleBox = new JComboBox<>(roles);

        JLabel userLabel = new JLabel("Username:");
        setLabelStyle(userLabel);
        JTextField username = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        setLabelStyle(passLabel);
        JPasswordField password = new JPasswordField();

        JLabel captchaLabel = new JLabel("Captcha (solve):");
        setLabelStyle(captchaLabel);
        JLabel captchaCode = new JLabel();
        captchaCode.setFont(new Font("Consolas", Font.BOLD, 18));
        captchaCode.setForeground(PRIMARY_LIGHT);
        generateCaptcha(captchaCode);
        JTextField captchaInput = new JTextField(14);
        JButton refresh = new JButton("↻");
        refresh.addActionListener(e -> generateCaptcha(captchaCode));
        refresh.setFocusable(false);

        JButton loginBtn = styledButtonStatic("Sign In");
        JButton back = styledButtonStatic("Back");
        back.setBackground(PRIMARY_LIGHT);

        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; formPanel.add(title, gbc);
        gbc.gridwidth=1;

        gbc.gridy++; gbc.gridx=0; formPanel.add(roleLabel, gbc);
        gbc.gridx=1; formPanel.add(roleBox, gbc);

        gbc.gridy++; gbc.gridx=0; formPanel.add(userLabel, gbc);
        gbc.gridx=1; formPanel.add(username, gbc);

        gbc.gridy++; gbc.gridx=0; formPanel.add(passLabel, gbc);
        gbc.gridx=1; formPanel.add(password, gbc);

        gbc.gridy++; gbc.gridx=0; formPanel.add(captchaLabel, gbc);
        gbc.gridx=1;
        JPanel capRow = new JPanel(new BorderLayout(8,0));
        capRow.setBackground(CARD_BG);
        JPanel leftCap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,0));
        leftCap.setBackground(CARD_BG);
        leftCap.add(captchaCode);
        leftCap.add(refresh);
        capRow.add(leftCap, BorderLayout.WEST);
        capRow.add(captchaInput, BorderLayout.CENTER);
        formPanel.add(capRow, gbc);

        gbc.gridy++; gbc.gridx=0; gbc.gridwidth=2;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER,16,8));
        btnRow.setBackground(CARD_BG);
        btnRow.add(loginBtn);
        btnRow.add(back);
        formPanel.add(btnRow, gbc);

        back.addActionListener(e -> {
            cards.removeAll();
            cards.add(buildLandingPanel(), "Landing");
            cards.revalidate();
            cards.repaint();
            cardLayout.show(cards, "Landing");
        });

        loginBtn.addActionListener(e -> {
            if (!captchaInput.getText().equals(currentCaptcha)) {
                JOptionPane.showMessageDialog(frame, "Incorrect captcha — try again", "Error", JOptionPane.ERROR_MESSAGE);
                generateCaptcha(captchaCode);
                return;
            }
            String role = (String)roleBox.getSelectedItem();
            if("School (Admin)".equals(role)) {
                if(username.getText().equals(ADMIN_USER) && new String(password.getPassword()).equals(ADMIN_PASS)) {
                    showAdminDashboard();
                }
                else {
                    JOptionPane.showMessageDialog(frame, "Invalid admin credentials", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
            else {
                String id = db.loginParent(username.getText().trim(), new String(password.getPassword()));
                if(id != null) {
                    currentParentId = id;
                    db.updateLastLogin(id);
                    showParentDashboard();
                }
                else {
                    JOptionPane.showMessageDialog(frame, "Invalid parent credentials", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return cardContainer(titledCard("Login", formPanel));
    }

    private JPanel buildRegisterPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setPreferredSize(new Dimension(800, 540));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,14,12,14);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Parent Registration");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(PRIMARY);
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; formPanel.add(title, gbc);
        gbc.gridwidth=1;

        JLabel userLabel = new JLabel("Choose Username (For login):");
        setLabelStyle(userLabel);
        gbc.gridy=1; gbc.gridx=0; formPanel.add(userLabel, gbc);
        JTextField username = new JTextField();
        gbc.gridx=1; formPanel.add(username, gbc);

        JLabel passLabel = new JLabel("Choose Password:");
        setLabelStyle(passLabel);
        gbc.gridy=2; gbc.gridx=0; formPanel.add(passLabel, gbc);
        JPasswordField password = new JPasswordField();
        gbc.gridx=1; formPanel.add(password, gbc);

        JLabel nameLabel = new JLabel("Full Name (For records):");
        setLabelStyle(nameLabel);
        gbc.gridy=3; gbc.gridx=0; formPanel.add(nameLabel, gbc);
        JTextField name = new JTextField();
        gbc.gridx=1; formPanel.add(name, gbc);

        JLabel emailLabel = new JLabel("Email Address:");
        setLabelStyle(emailLabel);
        gbc.gridy=4; gbc.gridx=0; formPanel.add(emailLabel, gbc);
        JTextField email = new JTextField();
        gbc.gridx=1; formPanel.add(email, gbc);

        JLabel phoneLabel = new JLabel("Phone Number:");
        setLabelStyle(phoneLabel);
        gbc.gridy=5; gbc.gridx=0; formPanel.add(phoneLabel, gbc);
        JTextField phone = new JTextField();
        gbc.gridx=1; formPanel.add(phone, gbc);

        gbc.gridy=6; gbc.gridx=0; gbc.gridwidth=2;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        btnRow.setBackground(CARD_BG);
        JButton registerBtn = styledButtonStatic("Create Account");
        JButton back = styledButtonStatic("Back to Login");
        back.setBackground(PRIMARY_LIGHT);
        btnRow.add(registerBtn);
        btnRow.add(back);
        formPanel.add(btnRow, gbc);

        registerBtn.addActionListener(e -> {
            String newParentId = generateUniqueIdStatic("P-");
            Parent p = new Parent(newParentId,
                                  username.getText().trim(),
                                  new String(password.getPassword()),
                                  name.getText().trim(),
                                  email.getText().trim(),
                                  phone.getText().trim());
            if (db.registerParent(p)) {
                JOptionPane.showMessageDialog(frame, "Registration successful — please login.");
                showLoginPanel();
            }
            else {
                JOptionPane.showMessageDialog(frame, "Registration failed — username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        back.addActionListener(e -> showLoginPanel());

        return cardContainer(titledCard("Register Parent", formPanel));
    }

    public static ImageIcon loadImageIconStatic(String path, int width, int height) {
        java.net.URL imgURL = ConnexGUI.class.getResource(path);
        if (imgURL != null) {
            ImageIcon icon = new ImageIcon(imgURL);
            Image img = icon.getImage();
            Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }
        else {
            System.err.println("Can't find image: " + path);
            return null;
        }
    }

    private void generateCaptcha(JLabel label) {
        Random r = new Random();
        int a = r.nextInt(8) + 1;
        int b = r.nextInt(8) + 1;
        currentCaptcha = String.valueOf(a + b);
        label.setText(a + " + " + b + " = ?");
    }

    private static class GradientHeader extends JPanel {
        private String text;
        private static final Color PRIMARY = new Color(136, 192, 108);
        private static final Color PRIMARY_LIGHT = new Color(175, 219, 151);

        GradientHeader(String text) {
            this.text = text;
            setPreferredSize(new Dimension(10, 110));
            setOpaque(false);
            setLayout(null);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            int w = getWidth(), h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, PRIMARY, w, h, PRIMARY_LIGHT);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
            super.paintComponent(g);
        }

        @Override
        public void paintChildren(Graphics g) {
            super.paintChildren(g);
            Graphics2D g2 = (Graphics2D) g;
            FontMetrics fm = g2.getFontMetrics(new Font("Segoe UI", Font.BOLD, 26));
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
            int textX = 120;
            int textY = getHeight() / 2 + fm.getAscent() / 2 - 6;
            g2.drawString(text, textX, textY);
        }

        @Override
        public void addNotify() {
            super.addNotify();
            JLabel logo = new JLabel(loadImageIconStatic("/resources/b517da61-83f2-41c6-80a9-befecb2dffc1.png", 80, 80));
            logo.setBounds(25, (getHeight() + 15), 80, 80);
            setLayout(null);
            add(logo);
        }
    }

    public static void main(String[] args) {
        try {
            SchoolDatabase db = new SchoolDatabase();
            new ConnexGUI(db);
        }
        catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
        }
    }
}
