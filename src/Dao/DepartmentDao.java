package Dao;

import Model.Department;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDao {

    // 查询所有学院
    public List<Department> getAll() throws SQLException {
        String sql = "SELECT * FROM department ORDER BY dept_id";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Department> departments = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Department department = new Department();
                department.setDeptId(rs.getInt("dept_id"));
                department.setDeptName(rs.getString("dept_name"));
                department.setDeptCode(rs.getString("dept_code"));
                departments.add(department);
            }
            return departments;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }
}