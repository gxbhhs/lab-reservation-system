package Dao;

import Model.Admin;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 管理员DAO类
public class AdminDao {

    // 管理员登录验证
    public Admin login(String username, String password) throws SQLException {
        String sql = "SELECT admin_id, username, password, admin_name, phone, email " +
                "FROM admin WHERE username = ? AND password = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setName(rs.getString("admin_name"));
                admin.setPhone(rs.getString("phone"));
                admin.setEmail(rs.getString("email"));
                return admin;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 根据ID查询管理员
    public Admin getById(int adminId) throws SQLException {
        String sql = "SELECT admin_id, username, password, admin_name, phone, email FROM admin WHERE admin_id = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, adminId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setName(rs.getString("admin_name"));
                admin.setPhone(rs.getString("phone"));
                admin.setEmail(rs.getString("email"));
                return admin;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 根据用户名查询管理员
    public Admin getByUsername(String username) throws SQLException {
        String sql = "SELECT admin_id, username, password, admin_name, phone, email FROM admin WHERE username = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Admin admin = new Admin();
                admin.setAdminId(rs.getInt("admin_id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setName(rs.getString("admin_name"));
                admin.setPhone(rs.getString("phone"));
                admin.setEmail(rs.getString("email"));
                return admin;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }
}