package com.sms.servlet;

import com.sms.dao.AdminDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Single Java Servlet handling both Administrator and Student login.
 * Pulls DAOs and PasswordEncoder from the Spring Core IoC container.
 */
@WebServlet(urlPatterns = {"/auth/admin-login", "/auth/student-login"})
public class LoginServlet extends HttpServlet {

    private AdminDAO adminDAO;
    private StudentDAO studentDAO;
    private PasswordEncoder passwordEncoder;

    @Override
    public void init() {
        WebApplicationContext ctx = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());
        this.adminDAO = ctx.getBean(AdminDAO.class);
        this.studentDAO = ctx.getBean(StudentDAO.class);
        this.passwordEncoder = ctx.getBean(PasswordEncoder.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        boolean isAdmin = "/auth/admin-login".equals(req.getServletPath());
        String loginPage = isAdmin ? "/admin/login" : "/student/login";
        String dashboardPage = isAdmin ? "/admin/dashboard" : "/student/dashboard";
        String ctx = req.getContextPath();

        String username = ValidationUtil.trim(req.getParameter("username"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (username.isEmpty() || password.isEmpty()) {
            resp.sendRedirect(ctx + loginPage + "?error=empty");
            return;
        }

        // Reject oversized passwords before BCrypt (72-byte limit)
        if (!ValidationUtil.isWithinPasswordByteLimit(password)) {
            resp.sendRedirect(ctx + loginPage + "?error=invalid");
            return;
        }

        try {
            if (isAdmin) {
                Admin admin = adminDAO.findByUsername(username);
                if (admin == null || !passwordEncoder.matches(password, admin.getPassword())) {
                    resp.sendRedirect(ctx + loginPage + "?error=invalid");
                    return;
                }
                createSessionAndCookie(req, resp, "ADMIN", admin.getAdminId(),
                        admin.getUsername(), admin.getFullName(), "sms_last_admin", ctx);
            } else {
                Student student = studentDAO.findByUsername(username);
                if (student == null || !passwordEncoder.matches(password, student.getPassword())) {
                    resp.sendRedirect(ctx + loginPage + "?error=invalid");
                    return;
                }
                createSessionAndCookie(req, resp, "STUDENT", student.getStudentId(),
                        student.getUsername(), student.getFullName(), "sms_last_student", ctx);
            }
            resp.sendRedirect(ctx + dashboardPage);
        } catch (SQLException e) {
            throw new ServletException("Database error during login", e);
        }
    }

    private void createSessionAndCookie(HttpServletRequest req, HttpServletResponse resp,
                                        String role, int userId, String username,
                                        String fullName, String cookieName, String ctx) {
        // Prevent session fixation: invalidate any previous session first
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("role", role);
        session.setAttribute("userId", userId);
        session.setAttribute("username", username);
        session.setAttribute("fullName", fullName);

        // "Welcome back" cookie (UI convenience only — auth always checks HttpSession)
        Cookie lastUser = new Cookie(cookieName, username);
        lastUser.setHttpOnly(true);
        lastUser.setMaxAge(7 * 24 * 60 * 60);
        lastUser.setPath(ctx.isEmpty() ? "/" : ctx);
        resp.addCookie(lastUser);
    }
}
