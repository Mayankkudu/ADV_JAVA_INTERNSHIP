package com.bookstore;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {

    private final AtomicInteger active = new AtomicInteger();

    @Override
    public void contextInitialized(ServletContextEvent e) {
        e.getServletContext().setAttribute("appStarted", new Date());
        e.getServletContext().setAttribute("activeSessions", active);
        System.out.println("BookStore application started");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {
        System.out.println("Session created; active sessions: " + active.incrementAndGet());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {
        System.out.println("Session destroyed; active sessions: " + active.decrementAndGet());
    }
}
