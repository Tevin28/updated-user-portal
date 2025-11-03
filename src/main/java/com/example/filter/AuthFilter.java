package com.example.filter;

import com.example.model.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.Instant;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final int SESSION_TIMEOUT_MINUTES = 15;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Allow public resources
        if (path.startsWith("/login") || path.startsWith("/register")
                || path.startsWith("/css") || path.startsWith("/js")
                || path.startsWith("/images") || path.equals("/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;

        if (currentUser == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        // Session timeout
        Long lastAccessTime = (Long) session.getAttribute("lastAccessTime");
        long now = Instant.now().getEpochSecond();
        if (lastAccessTime != null && (now - lastAccessTime) > (SESSION_TIMEOUT_MINUTES * 60)) {
            session.invalidate();
            res.sendRedirect(req.getContextPath() + "/login.jsp?timeout=true");
            return;
        }

        session.setAttribute("lastAccessTime", now);

        // Admin page check
        if (path.startsWith("/admin") && !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            res.sendRedirect(req.getContextPath() + "/accessDenied.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void destroy() { }
}
