package Dao;

import Model.Lab;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 实验室DAO类
public class LabDao {

    // 查询所有实验室
    public List<Lab> getAll() throws SQLException {
        String sql = "SELECT l.*, lt.type_name, d.dept_name FROM laboratory l " +
                "LEFT JOIN lab_type lt ON l.type_id = lt.type_id " +
                "LEFT JOIN department d ON l.dept_id = d.dept_id " +
                "ORDER BY l.lab_id";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Lab> laboratories = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Lab lab = new Lab();
                lab.setLabId(rs.getInt("lab_id"));
                lab.setLabName(rs.getString("lab_name"));
                lab.setLabCode(rs.getString("lab_code"));
                lab.setTypeId(rs.getInt("type_id"));
                lab.setDeptId(rs.getInt("dept_id"));
                lab.setCapacity(rs.getInt("capacity"));
                lab.setEquipment(rs.getString("equipment"));

                // 状态转换
                String statusStr = rs.getString("status");
                int status = 0;
                if ("维修中".equals(statusStr)) {
                    status = 1;
                } else if ("停用".equals(statusStr)) {
                    status = 2;
                }
                lab.setStatus(status);

                lab.setLocation(rs.getString("location"));
                lab.setTypeName(rs.getString("type_name"));
                lab.setDeptName(rs.getString("dept_name"));
                laboratories.add(lab);
            }
            return laboratories;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }

    // 查询可用实验室
    public List<Lab> getAvailableLabs() throws SQLException {
        String sql = "SELECT l.*, lt.type_name, d.dept_name FROM laboratory l " +
                "LEFT JOIN lab_type lt ON l.type_id = lt.type_id " +
                "LEFT JOIN department d ON l.dept_id = d.dept_id " +
                "WHERE l.status = '可用' ORDER BY l.lab_id";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Lab> laboratories = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Lab lab = new Lab();
                lab.setLabId(rs.getInt("lab_id"));
                lab.setLabName(rs.getString("lab_name"));
                lab.setLabCode(rs.getString("lab_code"));
                lab.setTypeId(rs.getInt("type_id"));
                lab.setDeptId(rs.getInt("dept_id"));
                lab.setCapacity(rs.getInt("capacity"));
                lab.setEquipment(rs.getString("equipment"));
                lab.setStatus(0); // 可用状态对应0
                lab.setLocation(rs.getString("location"));
                lab.setTypeName(rs.getString("type_name"));
                lab.setDeptName(rs.getString("dept_name"));
                laboratories.add(lab);
            }
            return laboratories;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }

    // 条件查询实验室 - StudentMainPanel中需要用到
    public List<Lab> search(Lab condition) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT l.*, lt.type_name, d.dept_name FROM laboratory l " +
                        "LEFT JOIN lab_type lt ON l.type_id = lt.type_id " +
                        "LEFT JOIN department d ON l.dept_id = d.dept_id " +
                        "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        // 类型条件
        if (condition.getTypeId() > 0) {
            sql.append(" AND l.type_id = ?");
            params.add(condition.getTypeId());
        }

        // 设备信息条件
        if (condition.getEquipment() != null && !condition.getEquipment().isEmpty()) {
            sql.append(" AND l.equipment LIKE ?");
            params.add("%" + condition.getEquipment() + "%");
        }

        // 状态条件（如果状态大于等于0）
        if (condition.getStatus() >= 0) {
            // 将int状态转换为数据库中的字符串状态
            String statusStr = "可用";
            if (condition.getStatus() == 1) {
                statusStr = "维修中";
            } else if (condition.getStatus() == 2) {
                statusStr = "停用";
            }
            sql.append(" AND l.status = ?");
            params.add(statusStr);
        }

        sql.append(" ORDER BY l.lab_id");

        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Lab> laboratories = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            rs = pstmt.executeQuery();

            while (rs.next()) {
                Lab lab = new Lab();
                lab.setLabId(rs.getInt("lab_id"));
                lab.setLabName(rs.getString("lab_name"));
                lab.setLabCode(rs.getString("lab_code"));
                lab.setTypeId(rs.getInt("type_id"));
                lab.setDeptId(rs.getInt("dept_id"));
                lab.setCapacity(rs.getInt("capacity"));
                lab.setEquipment(rs.getString("equipment"));

                // 状态转换：字符串 -> int
                String statusStr = rs.getString("status");
                int status = 0;
                if ("维修中".equals(statusStr)) {
                    status = 1;
                } else if ("停用".equals(statusStr)) {
                    status = 2;
                }
                lab.setStatus(status);

                lab.setLocation(rs.getString("location"));
                lab.setTypeName(rs.getString("type_name"));
                lab.setDeptName(rs.getString("dept_name"));
                laboratories.add(lab);
            }
            return laboratories;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 根据实验室编号查询 - StudentMainPanel中需要用到
    public Lab getByLabCode(String labCode) throws SQLException {
        String sql = "SELECT l.*, lt.type_name, d.dept_name FROM laboratory l " +
                "LEFT JOIN lab_type lt ON l.type_id = lt.type_id " +
                "LEFT JOIN department d ON l.dept_id = d.dept_id " +
                "WHERE l.lab_code = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, labCode);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Lab lab = new Lab();
                lab.setLabId(rs.getInt("lab_id"));
                lab.setLabName(rs.getString("lab_name"));
                lab.setLabCode(rs.getString("lab_code"));
                lab.setTypeId(rs.getInt("type_id"));
                lab.setDeptId(rs.getInt("dept_id"));
                lab.setCapacity(rs.getInt("capacity"));
                lab.setEquipment(rs.getString("equipment"));

                String statusStr = rs.getString("status");
                int status = 0;
                if ("维修中".equals(statusStr)) {
                    status = 1;
                } else if ("停用".equals(statusStr)) {
                    status = 2;
                }
                lab.setStatus(status);

                lab.setLocation(rs.getString("location"));
                lab.setTypeName(rs.getString("type_name"));
                lab.setDeptName(rs.getString("dept_name"));
                return lab;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 更新实验室状态
    public int updateStatus(int labId, int status) throws SQLException {
        // 将int状态转换为数据库中的字符串状态
        String statusStr = "可用";
        if (status == 1) {
            statusStr = "维修中";
        } else if (status == 2) {
            statusStr = "停用";
        }

        String sql = "UPDATE laboratory SET status = ? WHERE lab_id = ?";
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, statusStr);
            pstmt.setInt(2, labId);

            return pstmt.executeUpdate();
        } finally {
            DbUtil.close(con, pstmt, null);
        }
    }
}