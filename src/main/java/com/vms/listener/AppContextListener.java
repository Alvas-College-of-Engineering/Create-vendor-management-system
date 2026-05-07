package com.vms.listener;

import com.vms.util.DatabaseUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.SQLException;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            DatabaseUtil.initializeSchema();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to initialize database schema", ex);
        }
    }
}
