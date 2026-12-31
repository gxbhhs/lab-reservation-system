package Dao;

import Model.time;
import Util.DbUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// 时间段DAO类
public class timeDao {

    // 查询所有时间段 - 使用 time 视图
    public List<time> getAll() throws SQLException {
        String sql = "SELECT * FROM time ORDER BY slot_id";  // 修改：使用 time 视图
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
                timeSlot.setWeekDay(rs.getInt("week_day"));  // 使用 week_day 数字字段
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