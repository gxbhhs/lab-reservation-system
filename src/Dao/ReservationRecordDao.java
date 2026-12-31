package Dao;

import Model.ReservationRecord;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 预约记录DAO类
public class ReservationRecordDao {

    // 添加预约记录
    public int add(ReservationRecord record) throws SQLException {
        String sql = "INSERT INTO reservation_record(student_id, lab_id, slot_id, reservation_date, experiment_project, apply_time) " +
                "VALUES(?, ?, ?, ?, ?, NOW())";
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, record.getStudentId());
            pstmt.setInt(2, record.getLabId());
            pstmt.setInt(3, record.getSlotId());
            pstmt.setDate(4, record.getReservationDate());
            pstmt.setString(5, record.getExperimentProject());

            return pstmt.executeUpdate();
        } finally {
            DbUtil.close(con, pstmt, null);
        }
    }

    // 审批预约
    public int approve(int recordId, int adminId, String feedback) throws SQLException {
        String sql = "UPDATE reservation_record SET status = '已通过', approve_time = NOW(), admin_id = ?, feedback = ? WHERE record_id = ?";
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, adminId);
            pstmt.setString(2, feedback);
            pstmt.setInt(3, recordId);

            return pstmt.executeUpdate();
        } finally {
            DbUtil.close(con, pstmt, null);
        }
    }

    // 拒绝预约
    public int reject(int recordId, int adminId, String feedback) throws SQLException {
        String sql = "UPDATE reservation_record SET status = '已驳回', approve_time = NOW(), admin_id = ?, feedback = ? WHERE record_id = ?";
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, adminId);
            pstmt.setString(2, feedback);
            pstmt.setInt(3, recordId);

            return pstmt.executeUpdate();
        } finally {
            DbUtil.close(con, pstmt, null);
        }
    }

    // 查询所有预约记录
    public List<ReservationRecord> getAll() throws SQLException {
        String sql = "SELECT r.*, s.name as student_name, l.lab_name, t.slot_name, a.admin_name " +
                "FROM reservation_record r " +
                "LEFT JOIN student s ON r.student_id = s.student_id " +
                "LEFT JOIN laboratory l ON r.lab_id = l.lab_id " +
                "LEFT JOIN time_slot t ON r.slot_id = t.slot_id " +
                "LEFT JOIN admin a ON r.admin_id = a.admin_id " +
                "ORDER BY r.apply_time DESC";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<ReservationRecord> records = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                records.add(mapResultSetToReservationRecord(rs));
            }
            return records;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }

    // 查询学生预约记录
    public List<ReservationRecord> getByStudentId(String studentId) throws SQLException {
        String sql = "SELECT r.*, s.name as student_name, l.lab_name, t.slot_name, a.admin_name " +
                "FROM reservation_record r " +
                "LEFT JOIN student s ON r.student_id = s.student_id " +
                "LEFT JOIN laboratory l ON r.lab_id = l.lab_id " +
                "LEFT JOIN time_slot t ON r.slot_id = t.slot_id " +
                "LEFT JOIN admin a ON r.admin_id = a.admin_id " +
                "WHERE r.student_id = ? " +
                "ORDER BY r.apply_time DESC";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ReservationRecord> records = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, studentId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToReservationRecord(rs));
            }
            return records;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 查询待审批预约记录
    public List<ReservationRecord> getPendingRecords() throws SQLException {
        String sql = "SELECT r.*, s.name as student_name, l.lab_name, t.slot_name, a.admin_name " +
                "FROM reservation_record r " +
                "LEFT JOIN student s ON r.student_id = s.student_id " +
                "LEFT JOIN laboratory l ON r.lab_id = l.lab_id " +
                "LEFT JOIN time_slot t ON r.slot_id = t.slot_id " +
                "LEFT JOIN admin a ON r.admin_id = a.admin_id " +
                "WHERE r.status = '待审核' " +
                "ORDER BY r.apply_time DESC";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<ReservationRecord> records = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                records.add(mapResultSetToReservationRecord(rs));
            }
            return records;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }

    // 检查时间段冲突
    public boolean checkTimeConflict(int labId, int slotId, Date reservationDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservation_record " +
                "WHERE lab_id = ? AND slot_id = ? AND reservation_date = ? AND status IN ('待审核', '已通过')";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, labId);
            pstmt.setInt(2, slotId);
            pstmt.setDate(3, reservationDate);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 将ResultSet映射到ReservationRecord对象
    private ReservationRecord mapResultSetToReservationRecord(ResultSet rs) throws SQLException {
        ReservationRecord record = new ReservationRecord();
        record.setRecordId(rs.getInt("record_id"));
        record.setStudentId(rs.getString("student_id"));
        record.setLabId(rs.getInt("lab_id"));
        record.setSlotId(rs.getInt("slot_id"));
        record.setReservationDate(rs.getDate("reservation_date"));
        record.setExperimentProject(rs.getString("experiment_project"));
        record.setApplyTime(rs.getTimestamp("apply_time"));

        // 状态转换
        String statusStr = rs.getString("status");
        int status = 0;
        if ("已通过".equals(statusStr)) {
            status = 1;
        } else if ("已驳回".equals(statusStr)) {
            status = 2;
        } else if ("已完成".equals(statusStr)) {
            status = 3;
        } else if ("已取消".equals(statusStr)) {
            status = 4;
        }
        record.setStatus(status);

        record.setApproveTime(rs.getTimestamp("approve_time"));
        record.setAdminId(rs.getInt("admin_id"));
        record.setFeedback(rs.getString("feedback"));

        // 安全地获取可能为null的字段
        record.setStudentName(rs.getString("student_name"));
        record.setLabName(rs.getString("lab_name"));
        record.setSlotName(rs.getString("slot_name"));
        record.setAdminName(rs.getString("admin_name"));

        return record;
    }
}