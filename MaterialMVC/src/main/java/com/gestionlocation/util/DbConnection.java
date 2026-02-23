package com.gestionlocation.util;

import com.gestionlocation.config.DbConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public final class DbConnection {

    private static volatile Connection instance;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver MySQL introuvable.", e);
        }
    }

    private DbConnection() {}

    public static Connection getConnection() throws SQLException {
        Connection conn = instance;
        if (conn == null || conn.isClosed()) {
            synchronized (DbConnection.class) {
                conn = instance;
                if (conn == null || conn.isClosed()) {
                    instance = DriverManager.getConnection(
                            DbConfig.getUrl(),
                            DbConfig.getUser(),
                            DbConfig.getPassword()
                    );
                    conn = instance;
                }
            }
        }
        return wrapConnection(conn);
    }

    public static void closeSharedConnection() {
        synchronized (DbConnection.class) {
            if (instance != null) {
                try {
                    instance.close();
                } catch (SQLException ignored) {}
                instance = null;
            }
        }
    }

  
    private static Connection wrapConnection(Connection real) {
        return (Connection) Proxy.newProxyInstance(
                DbConnection.class.getClassLoader(),
                new Class<?>[] { Connection.class },
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("close".equals(method.getName())) {
                            return null;
                        }
                        return method.invoke(real, args);
                    }
                }
        );
    }
}
