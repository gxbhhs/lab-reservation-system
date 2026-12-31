package View;

import javax.swing.*;
import java.awt.*;

public class LabReservationSystem extends JFrame {
    private String currentUserType;
    private String currentUserId;
    private String currentUserName;

    private JTabbedPane tabbedPane;

    public LabReservationSystem(String userType, String userId, String userName) {
        this.currentUserType = userType;
        this.currentUserId = userId;
        this.currentUserName = userName;

        initUI();
        setVisible(true);
    }

    private void initUI() {
        setTitle("实验室预约管理系统 - " + currentUserName + " (" + currentUserType + ")");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();

        if ("学生".equals(currentUserType)) {
            // 学生功能
            tabbedPane.add("实验室查询与预约", new StudentMainPanel(currentUserId, currentUserName));
        } else {
            // 管理员功能
            tabbedPane.add("实验室管理", new AdminMainPanel());
        }

        // 系统信息标签页
        tabbedPane.add("系统信息", new SystemInfoPanel(currentUserType, currentUserId, currentUserName));

        add(tabbedPane);

        // 标题栏
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel titleLabel = new JLabel("欢迎: " + currentUserName + " | 身份: " + currentUserType);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrm().setVisible(true);
        });

        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.add(logoutButton, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);
    }
}