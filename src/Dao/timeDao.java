package Dao;

import Model.time;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 时间段DAO类
public class timeDao {

    // 查询所有时间段 - 直接查询 time_slot 表
    public List<time> getAll() throws SQLException {
        String sql = "SELECT slot_id, weekday, start_time, end_time, slot_name FROM time_slot ORDER BY slot_id";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<time> timeSlots = new ArrayList<>();

        try {
            con = DbUtil.getConnection();
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                time timeSlot = new time();
                timeSlot.setSlotId(rs.getInt("slot_id"));
                timeSlot.setStartTime(rs.getTime("start_time"));
                timeSlot.setEndTime(rs.getTime("end_time"));
                timeSlot.setSlotName(rs.getString("slot_name"));
                timeSlot.setStatus(0);
                timeSlots.add(timeSlot);
            }
            return timeSlots;
        } finally {
            DbUtil.close(con, stmt, rs);
        }
    }
}