package View;

import Dao.*;
import Model.*;
import Util.DbUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.List;
import java.util.Vector;

// 管理员主功能面板
public class AdminMainPanel extends JPanel {
    private Connection connection;
    private JTabbedPane adminTabbedPane;

    public AdminMainPanel() {
        connection = DbUtil.getConnection();
        if (connection == null) {
            JOptionPane.showMessageDialog(null, "数据库连接失败", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        adminTabbedPane = new JTabbedPane();

        // 预约审批面板
        adminTabbedPane.addTab("预约审批", createApprovalPanel());
        // 设备管理面板
        adminTabbedPane.addTab("设备管理", createEquipmentPanel());
        // 预约历史查询
        adminTabbedPane.addTab("预约历史", createReservationHistoryPanel());
        // 使用统计面板
        adminTabbedPane.addTab("使用统计", createUsageStatisticsPanel());

        add(adminTabbedPane, BorderLayout.CENTER);
    }

    // ==================== 预约审批功能 ====================

    private JPanel createApprovalPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 筛选面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("筛选条件"));

        filterPanel.add(new JLabel("状态筛选:"));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回"});
        filterPanel.add(statusCombo);

        JButton refreshButton = new JButton("刷新");
        filterPanel.add(refreshButton);

        panel.add(filterPanel, BorderLayout.NORTH);

        // 预约记录表格
        String[] columns = {"记录ID", "学生学号", "学生姓名", "实验室", "预约日期", "时间段", "实验项目", "状态", "申请时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable approvalTable = new JTable(tableModel);
        approvalTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(approvalTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton approveButton = new JButton("批准");
        JButton rejectButton = new JButton("拒绝");
        JButton detailButton = new JButton("查看详情");

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(detailButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 加载审批数据
        loadApprovalData(tableModel, "全部");

        // 事件监听
        statusCombo.addActionListener(e -> {
            String selectedStatus = (String) statusCombo.getSelectedItem();
            loadApprovalData(tableModel, selectedStatus);
        });

        refreshButton.addActionListener(e -> {
            String selectedStatus = (String) statusCombo.getSelectedItem();
            loadApprovalData(tableModel, selectedStatus);
        });

        approveButton.addActionListener(e -> {
            int selectedRow = approvalTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请选择要批准的记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int recordId = (int) tableModel.getValueAt(selectedRow, 0);
            updateReservationStatus(recordId, "已通过");
            loadApprovalData(tableModel, (String) statusCombo.getSelectedItem());
        });

        rejectButton.addActionListener(e -> {
            int selectedRow = approvalTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请选择要拒绝的记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int recordId = (int) tableModel.getValueAt(selectedRow, 0);
            updateReservationStatus(recordId, "已驳回");
            loadApprovalData(tableModel, (String) statusCombo.getSelectedItem());
        });

        detailButton.addActionListener(e -> {
            int selectedRow = approvalTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请选择要查看的记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int recordId = (int) tableModel.getValueAt(selectedRow, 0);
            showReservationDetail(recordId);
        });

        return panel;
    }

    private void loadApprovalData(DefaultTableModel tableModel, String statusFilter) {
        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT rr.record_id, rr.student_id, s.name as student_name, " +
                            "l.lab_name, rr.reservation_date, ts.slot_name, " +
                            "rr.experiment_project, rr.status, rr.apply_time " +
                            "FROM reservation_record rr " +
                            "LEFT JOIN student s ON rr.student_id = s.student_id " +
                            "LEFT JOIN laboratory l ON rr.lab_id = l.lab_id " +
                            "LEFT JOIN time_slot ts ON rr.slot_id = ts.slot_id " +
                            "WHERE 1=1 "
            );

            if (!"全部".equals(statusFilter)) {
                sql.append("AND rr.status = ? ");
            }

            sql.append("ORDER BY rr.apply_time DESC");

            PreparedStatement pstmt = connection.prepareStatement(sql.toString());
            if (!"全部".equals(statusFilter)) {
                pstmt.setString(1, statusFilter);
            }

            ResultSet rs = pstmt.executeQuery();

            tableModel.setRowCount(0);
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("record_id"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("student_name"));
                row.add(rs.getString("lab_name"));
                row.add(rs.getDate("reservation_date"));
                row.add(rs.getString("slot_name"));
                row.add(rs.getString("experiment_project"));
                row.add(rs.getString("status"));
                row.add(rs.getTimestamp("apply_time"));
                tableModel.addRow(row);
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateReservationStatus(int recordId, String status) {
        try {
            String sql = "UPDATE reservation_record SET status = ?, approve_time = NOW() WHERE record_id = ?";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, recordId);
            int rows = pstmt.executeUpdate();
            pstmt.close();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "操作成功！状态已更新为: " + status, "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "操作失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "操作失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReservationDetail(int recordId) {
        try {
            String sql = "SELECT rr.*, s.name as student_name, l.lab_name, " +
                    "ts.slot_name, ts.start_time, ts.end_time " +
                    "FROM reservation_record rr " +
                    "LEFT JOIN student s ON rr.student_id = s.student_id " +
                    "LEFT JOIN laboratory l ON rr.lab_id = l.lab_id " +
                    "LEFT JOIN time_slot ts ON rr.slot_id = ts.slot_id " +
                    "WHERE rr.record_id = ?";

            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, recordId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String detail = String.format(
                        "预约详情\n" +
                                "==========\n" +
                                "记录ID: %d\n" +
                                "学生学号: %s\n" +
                                "学生姓名: %s\n" +
                                "实验室: %s\n" +
                                "预约日期: %s\n" +
                                "时间段: %s (%s - %s)\n" +
                                "状态: %s\n" +
                                "申请时间: %s\n" +
                                "审批时间: %s\n" +
                                "反馈意见: %s\n\n" +
                                "实验项目:\n%s",
                        rs.getInt("record_id"),
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getString("lab_name"),
                        rs.getDate("reservation_date"),
                        rs.getString("slot_name"),
                        rs.getTime("start_time"),
                        rs.getTime("end_time"),
                        rs.getString("status"),
                        rs.getTimestamp("apply_time"),
                        rs.getTimestamp("approve_time") != null ? rs.getTimestamp("approve_time") : "未审批",
                        rs.getString("feedback") != null ? rs.getString("feedback") : "无",
                        rs.getString("experiment_project")
                );

                JTextArea textArea = new JTextArea(detail, 20, 50);
                textArea.setEditable(false);
                textArea.setLineWrap(true);
                textArea.setWrapStyleWord(true);

                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(600, 400));

                JOptionPane.showMessageDialog(this, scrollPane, "预约详情", JOptionPane.INFORMATION_MESSAGE);
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== 设备管理功能 ====================

    private JPanel createEquipmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 设备表格
        String[] columns = {"实验室ID", "实验室名称", "实验室编号", "设备信息", "状态", "位置"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4; // 设备和状态可编辑
            }
        };

        JTable equipmentTable = new JTable(tableModel);
        equipmentTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(equipmentTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton saveButton = new JButton("保存修改");
        JButton refreshButton = new JButton("刷新");
        buttonPanel.add(saveButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // 加载设备数据
        loadEquipmentData(tableModel);

        // 事件监听
        refreshButton.addActionListener(e -> loadEquipmentData(tableModel));

        saveButton.addActionListener(e -> {
            int rowCount = tableModel.getRowCount();
            try {
                int updatedCount = 0;
                for (int i = 0; i < rowCount; i++) {
                    int labId = (int) tableModel.getValueAt(i, 0);
                    String equipment = (String) tableModel.getValueAt(i, 3);
                    String statusStr = (String) tableModel.getValueAt(i, 4);

                    // 状态转换
                    String dbStatus = "可用";
                    if ("维修中".equals(statusStr)) {
                        dbStatus = "维修中";
                    } else if ("停用".equals(statusStr)) {
                        dbStatus = "停用";
                    }

                    String sql = "UPDATE laboratory SET equipment = ?, status = ? WHERE lab_id = ?";
                    PreparedStatement pstmt = connection.prepareStatement(sql);
                    pstmt.setString(1, equipment);
                    pstmt.setString(2, dbStatus);
                    pstmt.setInt(3, labId);

                    updatedCount += pstmt.executeUpdate();
                    pstmt.close();
                }

                if (updatedCount > 0) {
                    JOptionPane.showMessageDialog(this, "保存成功！更新了 " + updatedCount + " 条记录", "成功", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void loadEquipmentData(DefaultTableModel tableModel) {
        try {
            LabDao labDao = new LabDao();
            List<Lab> labs = labDao.getAll();

            tableModel.setRowCount(0);
            for (Lab lab : labs) {
                String statusStr;
                switch (lab.getStatus()) {
                    case 0: statusStr = "可用"; break;
                    case 1: statusStr = "维修中"; break;
                    case 2: statusStr = "停用"; break;
                    default: statusStr = "可用";
                }
                Object[] row = {
                        lab.getLabId(),
                        lab.getLabName(),
                        lab.getLabCode(),
                        lab.getEquipment(),
                        statusStr,
                        lab.getLocation()
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== 预约历史查询功能 ====================

    private JPanel createReservationHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("历史记录查询"));

        searchPanel.add(new JLabel("学号:"));
        JTextField studentIdField = new JTextField(10);
        searchPanel.add(studentIdField);

        searchPanel.add(new JLabel("实验室:"));
        JTextField labNameField = new JTextField(10);
        searchPanel.add(labNameField);

        searchPanel.add(new JLabel("状态:"));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已驳回", "已完成", "已取消"});
        searchPanel.add(statusCombo);

        JButton searchButton = new JButton("查询");
        JButton clearButton = new JButton("清空");
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        panel.add(searchPanel, BorderLayout.NORTH);

        // 历史记录表格
        String[] columns = {"记录ID", "学号", "姓名", "实验室", "预约日期", "时间段", "实验项目", "状态", "申请时间", "审批时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable historyTable = new JTable(tableModel);
        historyTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 加载历史数据
        loadReservationHistory(tableModel, "", "", "全部");

        // 事件监听
        searchButton.addActionListener(e -> {
            String studentId = studentIdField.getText().trim();
            String labName = labNameField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();
            loadReservationHistory(tableModel, studentId, labName, status);
        });

        clearButton.addActionListener(e -> {
            studentIdField.setText("");
            labNameField.setText("");
            statusCombo.setSelectedIndex(0);
            loadReservationHistory(tableModel, "", "", "全部");
        });

        return panel;
    }

    private void loadReservationHistory(DefaultTableModel tableModel, String studentId, String labName, String status) {
        try {
            StringBuilder sql = new StringBuilder(
                    "SELECT rr.record_id, rr.student_id, s.name as student_name, " +
                            "l.lab_name, rr.reservation_date, ts.slot_name, " +
                            "rr.experiment_project, rr.status, rr.apply_time, rr.approve_time " +
                            "FROM reservation_record rr " +
                            "LEFT JOIN student s ON rr.student_id = s.student_id " +
                            "LEFT JOIN laboratory l ON rr.lab_id = l.lab_id " +
                            "LEFT JOIN time_slot ts ON rr.slot_id = ts.slot_id " +
                            "WHERE 1=1 "
            );

            java.util.List<Object> params = new java.util.ArrayList<>();

            if (!studentId.isEmpty()) {
                sql.append("AND rr.student_id LIKE ? ");
                params.add("%" + studentId + "%");
            }

            if (!labName.isEmpty()) {
                sql.append("AND l.lab_name LIKE ? ");
                params.add("%" + labName + "%");
            }

            if (!"全部".equals(status)) {
                sql.append("AND rr.status = ? ");
                params.add(status);
            }

            sql.append("ORDER BY rr.apply_time DESC");

            PreparedStatement pstmt = connection.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            tableModel.setRowCount(0);
            int count = 0;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("record_id"));
                row.add(rs.getString("student_id"));
                row.add(rs.getString("student_name"));
                row.add(rs.getString("lab_name"));
                row.add(rs.getDate("reservation_date"));
                row.add(rs.getString("slot_name"));
                row.add(rs.getString("experiment_project"));
                row.add(rs.getString("status"));
                row.add(rs.getTimestamp("apply_time"));
                row.add(rs.getTimestamp("approve_time") != null ? rs.getTimestamp("approve_time") : "未审批");
                tableModel.addRow(row);
                count++;
            }

            rs.close();
            pstmt.close();

            // 安全地更新标签页标题
            final int finalCount = count;
            SwingUtilities.invokeLater(() -> {
                try {
                    if (adminTabbedPane.getTabCount() > 2) {
                        adminTabbedPane.setTitleAt(2, "预约历史(" + finalCount + ")");
                    }
                } catch (Exception e) {
                    System.out.println("更新标签页标题失败，但不影响功能: " + e.getMessage());
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==================== 使用统计功能 ====================

    private JPanel createUsageStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        try {
            StringBuilder stats = new StringBuilder();
            stats.append("=== 实验室使用统计 ===\n\n");

            // 1. 总体统计
            stats.append("1. 总体预约统计:\n");
            String totalSql = "SELECT " +
                    "COUNT(*) as total_reservations, " +
                    "SUM(CASE WHEN status = '已通过' THEN 1 ELSE 0 END) as approved_count, " +
                    "SUM(CASE WHEN status = '待审核' THEN 1 ELSE 0 END) as pending_count, " +
                    "SUM(CASE WHEN status = '已驳回' THEN 1 ELSE 0 END) as rejected_count " +
                    "FROM reservation_record";

            PreparedStatement pstmt = connection.prepareStatement(totalSql);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                stats.append(String.format("   总预约数: %d\n", rs.getInt("total_reservations")));
                stats.append(String.format("   已通过: %d\n", rs.getInt("approved_count")));
                stats.append(String.format("   待审核: %d\n", rs.getInt("pending_count")));
                stats.append(String.format("   已驳回: %d\n", rs.getInt("rejected_count")));
            }
            rs.close();
            pstmt.close();

            stats.append("\n");

            // 2. 各实验室使用率统计
            stats.append("2. 各实验室使用率:\n");
            String labUsageSql = "SELECT " +
                    "l.lab_name, " +
                    "COUNT(rr.record_id) as reservation_count, " +
                    "SUM(CASE WHEN rr.status = '已通过' THEN 1 ELSE 0 END) as approved_count " +
                    "FROM laboratory l " +
                    "LEFT JOIN reservation_record rr ON l.lab_id = rr.lab_id " +
                    "GROUP BY l.lab_id, l.lab_name " +
                    "ORDER BY reservation_count DESC";

            pstmt = connection.prepareStatement(labUsageSql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                String labName = rs.getString("lab_name");
                int total = rs.getInt("reservation_count");
                int approved = rs.getInt("approved_count");
                double usageRate = total > 0 ? (approved * 100.0 / total) : 0;

                stats.append(String.format("   %s: %d次预约 (通过率: %.1f%%)\n",
                        labName, total, usageRate));
            }
            rs.close();
            pstmt.close();

            stats.append("\n");

            // 3. 热门时间段统计
            stats.append("3. 热门时间段:\n");
            String timeSlotSql = "SELECT " +
                    "ts.slot_name, " +
                    "ts.weekday, " +
                    "COUNT(rr.record_id) as usage_count " +
                    "FROM time_slot ts " +
                    "LEFT JOIN reservation_record rr ON ts.slot_id = rr.slot_id " +
                    "GROUP BY ts.slot_id, ts.slot_name, ts.weekday " +
                    "ORDER BY usage_count DESC " +
                    "LIMIT 5";

            pstmt = connection.prepareStatement(timeSlotSql);
            rs = pstmt.executeQuery();

            int rank = 1;
            while (rs.next()) {
                String dayName = rs.getString("weekday");
                stats.append(String.format("   %d. %s(%s): %d次\n",
                        rank,
                        rs.getString("slot_name"),
                        dayName,
                        rs.getInt("usage_count")));
                rank++;
            }
            rs.close();
            pstmt.close();

            stats.append("\n");

            // 4. 学生预约统计
            stats.append("4. 学生预约排行:\n");
            String studentSql = "SELECT " +
                    "s.student_id, s.name, " +
                    "COUNT(rr.record_id) as reservation_count " +
                    "FROM student s " +
                    "LEFT JOIN reservation_record rr ON s.student_id = rr.student_id " +
                    "GROUP BY s.student_id, s.name " +
                    "ORDER BY reservation_count DESC " +
                    "LIMIT 5";

            pstmt = connection.prepareStatement(studentSql);
            rs = pstmt.executeQuery();

            rank = 1;
            while (rs.next()) {
                stats.append(String.format("   %d. %s(%s): %d次\n",
                        rank,
                        rs.getString("name"),
                        rs.getString("student_id"),
                        rs.getInt("reservation_count")));
                rank++;
            }
            rs.close();
            pstmt.close();

            statsArea.setText(stats.toString());

        } catch (SQLException e) {
            statsArea.setText("加载统计数据失败: " + e.getMessage());
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(statsArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 刷新按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新统计");
        refreshButton.addActionListener(e -> {
            adminTabbedPane.remove(3);
            adminTabbedPane.insertTab("使用统计", null, createUsageStatisticsPanel(), null, 3);
            adminTabbedPane.setSelectedIndex(3);
        });
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
}