package Util;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DbUtil {
    private static final Properties props = new Properties();
    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream in = DbUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                System.err.println("未找到 db.properties，请复制 src/db.properties.example 为 src/db.properties 并填写数据库配置");
            } else {
                props.load(in);
                url = props.getProperty("jdbc.url");
                user = props.getProperty("jdbc.username");
                password = props.getProperty("jdbc.password");
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            System.err.println("数据库配置或驱动加载失败！请检查：");
            System.err.println("1. MySQL服务是否启动");
            System.err.println("2. db.properties 是否存在且配置正确");
            System.err.println("3. mysql-connector-j 驱动是否已加入 lib");
            System.err.println("错误信息: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        if (url == null || user == null || password == null) {
            System.err.println("数据库配置缺失，请检查 src/db.properties 是否包含 jdbc.url、jdbc.username、jdbc.password");
            return null;
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("数据库连接成功！");
                return true;
            } else {
                System.out.println("数据库连接失败！");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("数据库连接异常：" + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}