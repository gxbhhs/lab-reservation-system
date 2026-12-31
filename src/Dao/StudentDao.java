package Dao;

import Model.Student;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 学生DAO类
public class StudentDao {

    // 学生登录验证
    public Student login(String studentId, String password) throws SQLException {
        String sql = "SELECT s.*, d.dept_name FROM student s " +
                "LEFT JOIN department d ON s.dept_id = d.dept_id " +
                "WHERE s.student_id = ? AND s.password = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setGender(rs.getString("gender"));
                student.setPhone(rs.getString("phone"));
                student.setEmail(rs.getString("email"));
                student.setDeptId(rs.getInt("dept_id"));
                student.setPassword(rs.getString("password"));
                student.setDeptName(rs.getString("dept_name"));
                return student;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }

    // 根据学号查询学生
    public Student getById(String studentId) throws SQLException {
        String sql = "SELECT s.*, d.dept_name FROM student s " +
                "LEFT JOIN department d ON s.dept_id = d.dept_id " +
                "WHERE s.student_id = ?";
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DbUtil.getConnection();
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, studentId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Student student = new Student();
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setGender(rs.getString("gender"));
                student.setPhone(rs.getString("phone"));
                student.setEmail(rs.getString("email"));
                student.setDeptId(rs.getInt("dept_id"));
                student.setPassword(rs.getString("password"));
                student.setDeptName(rs.getString("dept_name"));
                return student;
            }
            return null;
        } finally {
            DbUtil.close(con, pstmt, rs);
        }
    }
}