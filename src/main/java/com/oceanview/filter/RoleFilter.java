package com.oceanview.filter;

import com.oceanview.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * RoleFilter - Role-based access control filter.
 * Ensures only ADMIN users can access admin-specific pages.
 */
@WebFilter(urlPatterns = {"/pages/admin/*"})
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        if (session != null) {
            User user = (User) session.getAttribute("loggedInUser");
            if (user != null) {
                String uri = request.getRequestURI();
                if (uri.contains("/admin/") && !"ADMIN".equals(user.getRole())) {
                    response.sendRedirect(request.getContextPath() + "/pages/dashboard.html?error=unauthorized");
                    return;
                }
            }
        }
        chain.doFilter(req, res);
    }
}
