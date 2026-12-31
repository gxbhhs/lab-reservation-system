package View;

import Dao.*;
import Model.*;
import Util.DbUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Vector;

// 学生主功能面板
public class StudentMainPanel extends JPanel {
    private String studentId;
    private String studentName;
    private Connection connection;
    private JTabbedPane studentTabbedPane;

    public StudentMainPanel(String studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;

        connection = DbUtil.getConnection();
        if (connection == null) {
            JOptionPane.showMessageDialog(null, "数据库连接失败", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        studentTabbedPane = new JTabbedPane();

        studentTabbedPane.addTab("实验室查询", createLabSearchPanel());
        studentTabbedPane.addTab("我的预约", createMyReservationsPanel());

        add(studentTabbedPane, BorderLayout.CENTER);
    }

    // ==================== 实验室查询功能 ====================

    private JPanel createLabSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("查询条件"));

        searchPanel.add(new JLabel("实验室类型:"));
        JComboBox<String> typeCombo = new JComboBox<>();
        typeCombo.addItem("全部");

        try {
            labtypeDao typeDao = new labtypeDao();
            List<labtype> types = typeDao.getAll();
            for (labtype type : types) {
                typeCombo.addItem(type.getTypeName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        searchPanel.add(typeCombo);

        searchPanel.add(new JLabel("设备关键词:"));
        JTextField keywordField = new JTextField(15);
        searchPanel.add(keywordField);

        JButton searchButton = new JButton("查询");
        JButton clearButton = new JButton("清空");
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        panel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"编号", "实验室名称", "类型", "容纳人数", "设备信息", "状态", "位置"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable labTable = new JTable(tableModel);
        labTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(labTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton reserveButton = new JButton("预约实验室");
        buttonPanel.add(reserveButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 加载实验室数据
        loadLabData(tableModel);

        // 事件监听
        searchButton.addActionListener(e -> {
            try {
                LabDao labDao = new LabDao();
                Lab condition = new Lab();

                String selectedType = (String) typeCombo.getSelectedItem();
                if (!"全部".equals(selectedType)) {
                    labtypeDao typeDao = new labtypeDao();
                    List<labtype> types = typeDao.getAll();
                    for (labtype type : types) {
                        if (type.getTypeName().equals(selectedType)) {
                            condition.setTypeId(type.getTypeId());
                            break;
                        }
                    }
                }

                String keyword = keywordField.getText().trim();
                if (!keyword.isEmpty()) {
                    condition.setEquipment(keyword);
                }

                condition.setStatus(0); // 只显示可用的实验室

                List<Lab> labs = labDao.search(condition);
                tableModel.setRowCount(0);

                for (Lab lab : labs) {
                    String statusStr = lab.getStatus() == 0 ? "可用" : "不可用";
                    Object[] row = {
                            lab.getLabCode(),
                            lab.getLabName(),
                            lab.getTypeName(),
                            lab.getCapacity(),
                            lab.getEquipment(),
                            statusStr,
                            lab.getLocation()
                    };
                    tableModel.addRow(row);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "查询失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearButton.addActionListener(e -> {
            typeCombo.setSelectedIndex(0);
            keywordField.setText("");
            loadLabData(tableModel);
        });

        reserveButton.addActionListener(e -> {
            int selectedRow = labTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请选择要预约的实验室", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String labCode = (String) tableModel.getValueAt(selectedRow, 0);
            String labName = (String) tableModel.getValueAt(selectedRow, 1);

            showReservationDialog(labCode, labName);
        });

        return panel;
    }

    private void loadLabData(DefaultTableModel tableModel) {
        try {
            LabDao labDao = new LabDao();
            List<Lab> labs = labDao.getAll();

            tableModel.setRowCount(0);
            for (Lab lab : labs) {
                if (lab.getStatus() == 0) { // 只显示可用实验室
                    String statusStr = lab.getStatus() == 0 ? "可用" : "不可用";
                    Object[] row = {
                            lab.getLabCode(),
                            lab.getLabName(),
                            lab.getTypeName(),
                            lab.getCapacity(),
                            lab.getEquipment(),
                            statusStr,
                            lab.getLocation()
                    };
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== 我的预约功能 ====================

    private JPanel createMyReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"记录ID", "实验室", "预约日期", "时间段", "实验项目", "状态", "申请时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable reservationTable = new JTable(tableModel);
        reservationTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(reservationTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton refreshButton = new JButton("刷新");
        JButton cancelButton = new JButton("取消预约");
        buttonPanel.add(refreshButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 加载预约数据
        loadMyReservations(tableModel);

        // 事件监听
        refreshButton.addActionListener(e -> loadMyReservations(tableModel));

        cancelButton.addActionListener(e -> {
            int selectedRow = reservationTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请选择要取消的预约", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int recordId = (int) tableModel.getValueAt(selectedRow, 0);
            String status = (String) tableModel.getValueAt(selectedRow, 5);

            if ("已通过".equals(status)) {
                JOptionPane.showMessageDialog(this, "已通过的预约不能取消", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "确认取消此预约？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String sql = "DELETE FROM reservation_record WHERE record_id = ?";
                    PreparedStatement pstmt = connection.prepareStatement(sql);
                    pstmt.setInt(1, recordId);
                    pstmt.executeUpdate();
                    pstmt.close();

                    JOptionPane.showMessageDialog(this, "预约已取消", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadMyReservations(tableModel);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "取消失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        return panel;
    }

    private void loadMyReservations(DefaultTableModel tableModel) {
        try {
            String sql = "SELECT rr.record_id, l.lab_name, rr.reservation_date, " +
                    "ts.slot_name, rr.experiment_project, rr.status, rr.apply_time " +
                    "FROM reservation_record rr " +
                    "LEFT JOIN laboratory l ON rr.lab_id = l.lab_id " +
                    "LEFT JOIN time_slot ts ON rr.slot_id = ts.slot_id " +
                    "WHERE rr.student_id = ? " +
                    "ORDER BY rr.apply_time DESC";

            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("record_id"),
                        rs.getString("lab_name"),
                        rs.getDate("reservation_date"),
                        rs.getString("slot_name"),
                        rs.getString("experiment_project"),
                        rs.getString("status"),
                        rs.getTimestamp("apply_time")
                };
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== 预约对话框 ====================

    private void showReservationDialog(String labCode, String labName) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "实验室预约", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));

        formPanel.add(new JLabel("实验室:"));
        formPanel.add(new JLabel(labName + " (" + labCode + ")"));

        formPanel.add(new JLabel("学号:"));
        formPanel.add(new JLabel(studentId));

        formPanel.add(new JLabel("姓名:"));
        formPanel.add(new JLabel(studentName));

        formPanel.add(new JLabel("预约日期:"));
        JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        formPanel.add(dateField);

        formPanel.add(new JLabel("预约时段:"));
        JComboBox<String> timeSlotCombo = new JComboBox<>();
        try {
            timeDao timeDao = new timeDao();
            List<time> timeSlots = timeDao.getAll();
            for (time slot : timeSlots) {
                String displayText = String.format("%s (%s - %s)",
                        slot.getSlotName(),
                        slot.getStartTime().toString().substring(0, 5),
                        slot.getEndTime().toString().substring(0, 5));
                timeSlotCombo.addItem(displayText);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        formPanel.add(timeSlotCombo);

        formPanel.add(new JLabel("实验项目:"));
        JTextArea projectArea = new JTextArea(3, 20);
        projectArea.setLineWrap(true);
        JScrollPane projectScroll = new JScrollPane(projectArea);
        formPanel.add(projectScroll);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton submitButton = new JButton("提交");
        JButton cancelButton = new JButton("取消");

        submitButton.addActionListener(e -> {
            String dateStr = dateField.getText().trim();
            String project = projectArea.getText().trim();

            if (dateStr.isEmpty() || project.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请填写完整信息", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 获取实验室ID
                LabDao labDao = new LabDao();
                Lab lab = labDao.getByLabCode(labCode);

                if (lab == null) {
                    JOptionPane.showMessageDialog(dialog, "实验室不存在", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 获取时间段ID
                int slotIndex = timeSlotCombo.getSelectedIndex();
                if (slotIndex == -1) {
                    JOptionPane.showMessageDialog(dialog, "请选择预约时段", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                timeDao timeDao = new timeDao();
                List<time> timeSlots = timeDao.getAll();

                // 检查时间冲突
                ReservationRecordDao recordDao = new ReservationRecordDao();
                boolean hasConflict = recordDao.checkTimeConflict(lab.getLabId(),
                        timeSlots.get(slotIndex).getSlotId(), Date.valueOf(dateStr));

                if (hasConflict) {
                    JOptionPane.showMessageDialog(dialog, "该时间段已被预约", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 创建预约记录
                ReservationRecord record = new ReservationRecord();
                record.setStudentId(studentId);
                record.setLabId(lab.getLabId());
                record.setSlotId(timeSlots.get(slotIndex).getSlotId());
                record.setReservationDate(Date.valueOf(dateStr));
                record.setExperimentProject(project);

                int result = recordDao.add(record);

                if (result > 0) {
                    JOptionPane.showMessageDialog(dialog, "预约提交成功，请等待审批", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    // 刷新我的预约面板
                    studentTabbedPane.setSelectedIndex(1);
                } else {
                    JOptionPane.showMessageDialog(dialog, "预约提交失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "提交失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
}