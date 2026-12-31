package View;

import Dao.AdminDao;
import Dao.StudentDao;
import Model.Admin;
import Model.Student;

import javax.swing.*;
import java.awt.*;

public class LoginFrm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> userTypeCombo;

    public LoginFrm() {
        initComponents();
    }

    private void initComponents() {
        setTitle("实验室预约管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题
        JLabel titleLabel = new JLabel("实验室预约管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.add(new JLabel("用户类型:"));
        userTypeCombo = new JComboBox<>(new String[]{"学生", "管理员"});
        formPanel.add(userTypeCombo);
        formPanel.add(new JLabel("用户名:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);
        formPanel.add(new JLabel("密码:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        JButton loginBtn = new JButton("登录");
        JButton exitBtn = new JButton("退出");
        loginBtn.addActionListener(e -> login());
        exitBtn.addActionListener(e -> System.exit(0));
        formPanel.add(loginBtn);
        formPanel.add(exitBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String userType = (String) userTypeCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if ("学生".equals(userType)) {
                StudentDao studentDao = new StudentDao();
                Student student = studentDao.login(username, password);
                if (student != null) {
                    // 打开主界面 - 使用正确的类名
                    new LabReservationSystem("学生", student.getStudentId(), student.getName()).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "学号或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                AdminDao adminDao = new AdminDao();
                Admin admin = adminDao.login(username, password);
                if (admin != null) {
                    // 打开主界面 - 使用正确的类名
                    new LabReservationSystem("管理员", String.valueOf(admin.getAdminId()), admin.getName()).setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "登录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 主运行方法
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrm().setVisible(true);
        });
    }
}
