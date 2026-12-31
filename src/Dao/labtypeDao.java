package Dao;

import Model.labtype;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 实验室类型DAO类
public class labtypeDao {

    // 查询所有实验室类型
    public List<labtype> getAll() throws SQLException {
        String sql = "SELECT * FROM lab_type ORDER BY type_id";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<labtype> labTypes = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                labtype labType = new labtype();
                labType.setTypeId(rs.getInt("type_id"));
                labType.setTypeName(rs.getString("type_name"));
                labType.setTypeDesc(rs.getString("description"));
                labTypes.add(labType);
            }
            return labTypes;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }
}