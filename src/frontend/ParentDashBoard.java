package frontend;

import backend.SchoolDatabase;
import backend.Student;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ParentDashBoard extends JPanel {
    private final SchoolDatabase db;
    private final String parentId;
    private final Runnable onLogout;

    private DefaultListModel<String> approvedChildrenModel;
    private DefaultListModel<String> conversationModel;
    private DefaultListModel<String> notificationsModel;

    private static final Color PRIMARY = new Color(136, 192, 108);
    private static final Color PRIMARY_LIGHT = new Color(175, 219, 151);
    private static final Color BG = new Color(240, 255, 240);
    private static final Font SUB_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public ParentDashBoard(SchoolDatabase db, String parentId, Runnable onLogout) {
        this.db = db;
        this.parentId = parentId;
        this.onLogout = onLogout;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);

        // Top bar
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PRIMARY);
        top.setPreferredSize(new Dimension(100, 70));

        JLabel header = new JLabel("Parent Dashboard (ID: " + parentId + ")");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBorder(new EmptyBorder(16, 10, 16, 10));
        top.add(header, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(PRIMARY_LIGHT);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> onLogout.run());
        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topRight.setBackground(PRIMARY);
        topRight.add(logoutBtn);
        top.add(topRight, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        notificationsModel = new DefaultListModel<>();
        approvedChildrenModel = new DefaultListModel<>();
        conversationModel = new DefaultListModel<>();

        // Side panel for notifications and children list
        JList<String> notificationList = new JList<>(notificationsModel);
        notificationList.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Announcements"));
        JScrollPane notificationScroll = new JScrollPane(notificationList);
        notificationScroll.setPreferredSize(new Dimension(320, 150));

        JList<String> childrenList = new JList<>(approvedChildrenModel);
        childrenList.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Your Children"));
        JScrollPane childrenScroll = new JScrollPane(childrenList);
        childrenScroll.setPreferredSize(new Dimension(320, 350));

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBackground(BG);
        sidePanel.add(notificationScroll);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        sidePanel.add(childrenScroll);

        add(sidePanel, BorderLayout.WEST);

        // Center panel for Add Child Request and Messaging panel
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        centerPanel.setBackground(BG);
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Add Child form
        JPanel addChildPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        addChildPanel.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Add Child Request"));
        addChildPanel.setBackground(Color.WHITE);

        JTextField nameField = new JTextField();
        JTextField gradeField = new JTextField();
        JTextField ageField = new JTextField();
        JButton addRequestBtn = ConnexGUI.styledButtonStatic("Submit Request");
        addRequestBtn.setBackground(PRIMARY_LIGHT);

        addChildPanel.add(new JLabel("Full Name of Child:"));
        addChildPanel.add(nameField);
        addChildPanel.add(new JLabel("Class/Grade:"));
        addChildPanel.add(gradeField);
        addChildPanel.add(new JLabel("Age:"));
        addChildPanel.add(ageField);
        addChildPanel.add(new JLabel());
        addChildPanel.add(addRequestBtn);

        centerPanel.add(addChildPanel);

        // Messaging panel
        JList<String> conversationList = new JList<>(conversationModel);
        conversationList.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Conversation with Admin"));
        JScrollPane conversationScroll = new JScrollPane(conversationList);

        JTextArea messageInput = new JTextArea(4, 25);
        JButton sendMsgBtn = ConnexGUI.styledButtonStatic("Send");
        sendMsgBtn.setBackground(PRIMARY_LIGHT);

        JPanel msgInputPanel = new JPanel(new BorderLayout());
        msgInputPanel.add(new JScrollPane(messageInput), BorderLayout.CENTER);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(sendMsgBtn);
        msgInputPanel.add(btnPanel, BorderLayout.SOUTH);

        JPanel messagingPanel = new JPanel(new BorderLayout(10, 10));
        messagingPanel.setBackground(BG);
        messagingPanel.add(conversationScroll, BorderLayout.CENTER);
        messagingPanel.add(msgInputPanel, BorderLayout.SOUTH);

        centerPanel.add(messagingPanel);

        add(centerPanel, BorderLayout.CENTER);

        // Action handlers
        addRequestBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String grade = gradeField.getText().trim();
            int age;
            try {
                age = Integer.parseInt(ageField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Age must be a valid number.");
                return;
            }
            if (name.isEmpty() || grade.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all the fields.");
                return;
            }
            String requestId = ConnexGUI.generateUniqueIdStatic("CR-");
            boolean success = db.addChildRequest(requestId, parentId, name, grade, age);
            if (success) {
                JOptionPane.showMessageDialog(this, "Child addition request sent to admin.");
                nameField.setText("");
                gradeField.setText("");
                ageField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to send child request.");
            }
        });

        sendMsgBtn.addActionListener(e -> {
            String msg = messageInput.getText().trim();
            if (msg.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cannot send empty message.");
                return;
            }
            String msgId = ConnexGUI.generateUniqueIdStatic("M-");
            db.sendMessage(msgId, parentId, "Parent", msg);
            messageInput.setText("");
            refreshConversation();
        });

        // Initial data loads
        refreshNotifications();
        refreshChildren();
        refreshConversation();
    }

    private void refreshNotifications() {
        notificationsModel.clear();
        List<String> notifications = db.getNotifications();
        for (String n : notifications)
            notificationsModel.addElement(n);
    }

    private void refreshChildren() {
        approvedChildrenModel.clear();
        List<Student> children = db.getApprovedStudentsByParent(parentId);
        for (Student s : children) {
            approvedChildrenModel.addElement("Name: " + s.getName() + " | Class: " + s.getGrade() + " | Age: " + s.getAge());
        }
    }

    private void refreshConversation() {
        conversationModel.clear();
        List<String> messages = db.getConversation(parentId);
        for (String m : messages)
            conversationModel.addElement(m);
    }
}
