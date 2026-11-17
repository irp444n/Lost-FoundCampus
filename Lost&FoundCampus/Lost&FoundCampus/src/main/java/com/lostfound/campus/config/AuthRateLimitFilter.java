package com.lostfound.campus.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.*;

public class AuthRateLimitFilter extends OncePerRequestFilter {
    private record Window(long start, int attempts) {}
    private final Map<String, Window> windows = new HashMap<>();
    private synchronized boolean allow(String key, int limit) {
        long now = System.currentTimeMillis();
        windows.entrySet().removeIf(e -> now - e.getValue().start() >= 60_000);
        Window window = windows.get(key);
        if (window == null) {
            if (windows.size() >= 10_000) return false;
            windows.put(key, new Window(now, 1)); return true;
        }
        if (window.attempts() >= limit) return false;
        windows.put(key, new Window(window.start(), window.attempts() + 1)); return true;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                               FilterChain chain) throws ServletException, IOException {
        if ("POST".equals(request.getMethod()) && Set.of("/login", "/register").contains(request.getServletPath())) {
            String email = Optional.ofNullable(request.getParameter("email")).orElse("").strip().toLowerCase(Locale.ROOT);
            if (email.length() > 150 || !allow(request.getRemoteAddr() + "|" + request.getServletPath(), 30)
                || !allow(request.getRemoteAddr() + "|" + email + "|" + request.getServletPath(), 5)) {
                response.setStatus(429); response.setHeader("Retry-After", "60");
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("Terlalu banyak percobaan. Tunggu satu menit, lalu coba kembali.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
