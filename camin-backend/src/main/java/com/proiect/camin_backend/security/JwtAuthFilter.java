package com.proiect.camin_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    // 1) Sari complet peste Swagger & auth endpoints
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getServletPath();
        return p.startsWith("/v3/api-docs")
                || p.startsWith("/swagger-ui")
                || p.equals("/swagger-ui.html")
                || p.startsWith("/swagger-resources")
                || p.startsWith("/webjars")
                || p.equals("/")
                // doar rutele PUBLICe:
                || p.equals("/api/v1/auth/login")
                || p.equals("/api/v1/auth/refresh");
        // NU mai pune p.startsWith("/api/v1/auth")
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String token = auth.substring(7);
        try {
            String email = jwtService.extractSubject(token);
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails ud = userDetailsService.loadUserByUsername(email);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            // optional: logeaza, dar nu arunca; lasa requestul sa fie tratat ca neautentificat
            // System.out.println("JWT invalid: " + e.getMessage());
        }

        // 🔒 LOG cu protectie: NU mai arunca NPE cand nu s-a setat Authentication
        var a = SecurityContextHolder.getContext().getAuthentication();
        if (a != null) {
            System.out.println("AUTH " + a.getName() + " -> " + a.getAuthorities());
        } else {
            System.out.println("AUTH null (no authentication)");
        }

        chain.doFilter(req, res);
    }

}
