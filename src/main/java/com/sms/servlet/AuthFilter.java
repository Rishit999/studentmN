package com.sms.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet Filter implementing session verification and role-based access control (RBAC).
 * Uses getServletPath() (decoded, path-parameters stripped) instead of raw getRequestURI()
 * to prevent bypasses like /admin;x/dashboard or /%61dmin/dashboard.
 */
@WebFilter(urlPatterns = "/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String servletPath = req.getServletPath();
        String pathInfo = req.getPathInfo();
        String path = (pathInfo != null) ? servletPath + pathInfo : servletPath;

        boolean isAdminRoute = path.startsWith("/admin/");
        boolean isStudentRoute = path.startsWith("/student/");

        // Skip non-protected routes and public login/registration pages
        if ((!isAdminRoute && !isStudentRoute)
                || path.equals("/admin/login")
                || path.equals("/student/login")
                || path.equals("/student/register")) {
            chain.doFilter(request, response);
            return;
        }

        // Prevent browser from showing cached protected pages after logout
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        String ctx = req.getContextPath();
        HttpSession session = req.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        if (isAdminRoute && !"ADMIN".equals(role)) {
            resp.sendRedirect(ctx + "/admin/login?error=unauthorized");
            return;
        }
        if (isStudentRoute && !"STUDENT".equals(role)) {
            resp.sendRedirect(ctx + "/student/login?error=unauthorized");
            return;
        }

        chain.doFilter(request, response);
    }
}
