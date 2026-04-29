package frontend;

import backend.ChildRequest;
import backend.SchoolDatabase;
import backend.Student;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class AdminDashBoard extends JPanel {
    private final SchoolDatabase db;
    private final Runnable onLogout;

    private DefaultListModel<String> studentsModel;
    private DefaultListModel<String> contactMsgsModel;
    private DefaultListModel<String> pendingRequestsModel;
    private DefaultListModel<String> notificationsModel;

    private static final Color PRIMARY = new Color(136, 192, 108);
    private static final Color PRIMARY_LIGHT = new Color(175, 219, 151);
    private static final Color BG = new Color(240, 255, 240);
    private static final Color DELETE_RED = new Color(220, 80, 80);
    private static final Font SUB_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public AdminDashBoard(SchoolDatabase db, Runnable onLogout) {
        this.db = db;
        this.onLogout = onLogout;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(BG);

        // Top panel with title and logout button
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PRIMARY);
        top.setPreferredSize(new Dimension(100, 70));
        JLabel header = new JLabel("School Admin Dashboard");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(Color.WHITE);
        header.setBorder(new EmptyBorder(14, 14, 14, 14));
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

        // Initialize models
        studentsModel = new DefaultListModel<>();
        contactMsgsModel = new DefaultListModel<>();
        pendingRequestsModel = new DefaultListModel<>();
        notificationsModel = new DefaultListModel<>();

        // ── LEFT PANEL ──
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setPreferredSize(new Dimension(400, 600));
        leftPanel.setBackground(BG);

        // Students list
        JList<String> studentList = new JList<>(studentsModel);
        studentList.setBorder(new TitledBorder(new LineBorder(PRIMARY, 1), "Students (Parent ID Included)"));
        JScrollPane studentScroll = new JScrollPane(studentList);
        studentScroll.setPreferredSize(new Dimension(400, 300));
        leftPanel.add(studentScroll, BorderLayout.NORTH);

        // Pending Child Requests list
        JList<String> pendingList = new JList<>(pendingRequestsModel);
        pendingList.setBorder(new TitledBorder(new LineBorder(PRIMARY, 1), "Pending Child Requests"));
        JScrollPane pendingScroll = new JScrollPane(pendingList);
        pendingScroll.setPreferredSize(new Dimension(400, 250));
        leftPanel.add(pendingScroll, BorderLayout.CENTER);

        // Approve/Reject buttons
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        btnPanel.add(approveBtn);
        btnPanel.add(rejectBtn);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);

        // ── RIGHT PANEL ──
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(BG);

        // -- Notifications section with Delete button --
        JList<String> notificationList = new JList<>(notificationsModel);
        notificationList.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "School Notifications"));
        JScrollPane notificationScroll = new JScrollPane(notificationList);

        JButton deleteNotifBtn = new JButton("Delete Selected Notification");
        deleteNotifBtn.setBackground(DELETE_RED);
        deleteNotifBtn.setForeground(Color.WHITE);
        deleteNotifBtn.setFocusPainted(false);

        JPanel notifPanel = new JPanel(new BorderLayout(4, 4));
        notifPanel.setBackground(BG);
        notifPanel.add(notificationScroll, BorderLayout.CENTER);
        notifPanel.add(deleteNotifBtn, BorderLayout.SOUTH);
        notifPanel.setPreferredSize(new Dimension(10, 190));

        rightPanel.add(notifPanel, BorderLayout.NORTH);

        // -- Parent Messages section with Delete button --
        JList<String> messageList = new JList<>(contactMsgsModel);
        messageList.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Parent Contact Messages"));
        JScrollPane messageScroll = new JScrollPane(messageList);

        JButton deleteMsgBtn = new JButton("Delete Selected Message");
        deleteMsgBtn.setBackground(DELETE_RED);
        deleteMsgBtn.setForeground(Color.WHITE);
        deleteMsgBtn.setFocusPainted(false);

        JPanel msgPanel = new JPanel(new BorderLayout(4, 4));
        msgPanel.setBackground(BG);
        msgPanel.add(messageScroll, BorderLayout.CENTER);
        msgPanel.add(deleteMsgBtn, BorderLayout.SOUTH);

        rightPanel.add(msgPanel, BorderLayout.CENTER);

        // -- Reply panel --
        JTextArea replyArea = new JTextArea(5, 30);
        JButton sendReplyBtn = ConnexGUI.styledButtonStatic("Send Reply");
        sendReplyBtn.setBackground(PRIMARY_LIGHT);
        JPanel replyBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        replyBtnPanel.add(sendReplyBtn);

        JPanel replyPanel = new JPanel(new BorderLayout());
        replyPanel.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Reply to Parent"));
        replyPanel.add(new JScrollPane(replyArea), BorderLayout.CENTER);
        replyPanel.add(replyBtnPanel, BorderLayout.SOUTH);

        rightPanel.add(replyPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        // ── BOTTOM — Publish Announcement ──
        JPanel postNotifPanel = new JPanel(new BorderLayout(8, 8));
        postNotifPanel.setBackground(BG);
        postNotifPanel.setBorder(new TitledBorder(new LineBorder(PRIMARY_LIGHT, 1), "Publish Announcement"));

        JTextField notifInput = new JTextField();
        JButton postNotifBtn = ConnexGUI.styledButtonStatic("Publish");
        postNotifBtn.setBackground(PRIMARY_LIGHT);

        postNotifPanel.add(notifInput, BorderLayout.CENTER);
        postNotifPanel.add(postNotifBtn, BorderLayout.EAST);

        add(postNotifPanel, BorderLayout.SOUTH);

        // ── Load data ──
        refreshStudentList();
        refreshPendingRequests();
        refreshContactMessages();
        refreshNotifications();

        // ── EVENT HANDLERS ──

        approveBtn.addActionListener(e -> {
            int idx = pendingList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select a request to approve.");
                return;
            }
            String selected = pendingRequestsModel.getElementAt(idx);
            String requestId = extractRequestId(selected);
            if (requestId == null) {
                JOptionPane.showMessageDialog(this, "Invalid request selected.");
                return;
            }
            if (db.approveChildRequest(requestId)) {
                JOptionPane.showMessageDialog(this, "Request approved.");
                refreshPendingRequests();
                refreshStudentList();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to approve request.");
            }
        });

        rejectBtn.addActionListener(e -> {
            int idx = pendingList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select a request to reject.");
                return;
            }
            String selected = pendingRequestsModel.getElementAt(idx);
            String requestId = extractRequestId(selected);
            if (requestId == null) {
                JOptionPane.showMessageDialog(this, "Invalid request selected.");
                return;
            }
            if (db.rejectChildRequest(requestId)) {
                JOptionPane.showMessageDialog(this, "Request rejected.");
                refreshPendingRequests();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to reject request.");
            }
        });

        sendReplyBtn.addActionListener(e -> {
            int idx = messageList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select a message to reply.");
                return;
            }
            String reply = replyArea.getText().trim();
            if (reply.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Reply cannot be empty.");
                return;
            }
            String selectedMsg = contactMsgsModel.getElementAt(idx);
            String parentId = extractParentId(selectedMsg);
            if (parentId == null) {
                JOptionPane.showMessageDialog(this, "Failed to extract Parent ID.");
                return;
            }
            String msgId = ConnexGUI.generateUniqueIdStatic("M-");
            db.sendMessage(msgId, parentId, "Admin", reply);
            replyArea.setText("");
            refreshContactMessages();
            JOptionPane.showMessageDialog(this, "Reply sent successfully.");
        });

        postNotifBtn.addActionListener(e -> {
            String text = notifInput.getText().trim();
            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Notification cannot be empty.");
                return;
            }
            String id = ConnexGUI.generateUniqueIdStatic("N-");
            db.addNotification(id, text);
            notifInput.setText("");
            refreshNotifications();
            JOptionPane.showMessageDialog(this, "Announcement published.");
        });

        deleteNotifBtn.addActionListener(e -> {
            int idx = notificationList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select the notification");
                return;
            }
            String selected = notificationsModel.getElementAt(idx);
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Yeh notification delete karein?\n\n" + selected,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (db.deleteNotification(selected)) {
                    refreshNotifications();
                    JOptionPane.showMessageDialog(this, "Notification deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed. Please try again.");
                }
            }
        });

        deleteMsgBtn.addActionListener(e -> {
            int idx = messageList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Please select the message.");
                return;
            }
            String selected = contactMsgsModel.getElementAt(idx);
            String parentId = extractParentId(selected);
            if (parentId == null) {
                JOptionPane.showMessageDialog(this, "Couldnt extract parent ID.");
                return;
            }
            // Extract actual message text after "Parent X: "
            String msgText = selected.substring(selected.indexOf(parentId) + parentId.length() + 2).trim();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Do you want to delete the message?\n\n" + selected,
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (db.deleteMessage(parentId, msgText)) {
                    refreshContactMessages();
                    JOptionPane.showMessageDialog(this, "Message deleted successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed. Please try again.");
                }
            }
        });
    }

    private void refreshStudentList() {
        studentsModel.clear();
        List<Student> students = db.getAllStudents();
        for (Student s : students) {
            String line = String.format("%s - %s | Class: %s | Age: %d | Parent: %s",
                    s.getId(), s.getName(), s.getGrade(), s.getAge(), s.getParentId());
            studentsModel.addElement(line);
        }
    }

    private void refreshPendingRequests() {
        pendingRequestsModel.clear();
        List<ChildRequest> requests = db.getPendingChildRequests();
        for (ChildRequest cr : requests) {
            String text = String.format("%s - %s | Grade: %s | Age: %d | ParentID: %s",
                    cr.getRequestId(), cr.getName(), cr.getGrade(), cr.getAge(), cr.getParentId());
            pendingRequestsModel.addElement(text);
        }
    }

    private void refreshContactMessages() {
        contactMsgsModel.clear();
        List<String> messages = db.getParentMessagesForAdmin();
        for (String m : messages) {
            contactMsgsModel.addElement(m);
        }
    }

    private void refreshNotifications() {
        notificationsModel.clear();
        List<String> notifications = db.getNotifications();
        for (String n : notifications) {
            notificationsModel.addElement(n);
        }
    }

    private String extractRequestId(String text) {
        try {
            int space = text.indexOf(' ');
            return (space > 0) ? text.substring(0, space) : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String extractParentId(String msg) {
        try {
            int start = msg.indexOf("Parent ") + 7;
            int end = msg.indexOf(":", start);
            return msg.substring(start, end).trim();
        } catch (Exception e) {
            return null;
        }
    }
}