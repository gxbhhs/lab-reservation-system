package View;

import javax.swing.*;
import java.awt.*;

public class SystemInfoPanel extends JPanel {

    public SystemInfoPanel(String userType, String userId, String userName) {
        initComponents(userType, userId, userName);
    }

    private void initComponents(String userType, String userId, String userName) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        StringBuilder info = new StringBuilder();
        info.append("=== 系统信息 ===\n\n");
        info.append("当前用户: ").append(userName).append("\n");
        info.append("用户类型: ").append(userType).append("\n");
        info.append("用户ID: ").append(userId).append("\n\n");

        info.append("=== 系统功能 ===\n");
        if ("学生".equals(userType)) {
            info.append("1. 实验室查询 - 查询可用实验室\n");
            info.append("2. 预约实验室 - 选择实验室进行预约\n");
            info.append("3. 我的预约 - 查看和管理个人预约\n");
        } else {
            info.append("1. 预约审批 - 审批学生预约申请\n");
            info.append("2. 设备管理 - 管理实验室设备信息\n");
            info.append("3. 预约历史查询 - 查看所有预约记录\n");
            info.append("4. 使用统计 - 查看实验室使用情况\n");
        }

        info.append("\n=== 使用说明 ===\n");
        info.append("1. 使用标签页切换不同功能\n");
        info.append("2. 表格中可查看详细信息，双击查看详情\n");
        info.append("3. 使用筛选功能快速查找所需信息\n");
        info.append("4. 点击相应按钮执行预约、审批等操作\n");

        if ("学生".equals(userType)) {
            info.append("5. 预约时请填写完整的实验项目信息\n");
            info.append("6. 可在'我的预约'中查看预约状态\n");
        } else {
            info.append("5. 审批时请仔细审核实验项目内容\n");
            info.append("6. 驳回预约请务必填写反馈意见\n");
        }

        info.append("\n=== 注意事项 ===\n");
        info.append("1. 学生预约实验室需至少提前2天申请\n");
        info.append("2. 同一学生在同一时间段不可重复预约相同实验室\n");
        info.append("3. 预约需等待管理员审批，审批后方可使用\n");
        info.append("4. 已通过的预约如需取消，需提前1天申请\n");
        info.append("5. 如遇系统问题请及时联系实验室管理员\n");
        info.append("6. 使用实验室设备需按规范操作\n");

        infoArea.setText(info.toString());

        JScrollPane scrollPane = new JScrollPane(infoArea);
        add(scrollPane, BorderLayout.CENTER);
    }
}