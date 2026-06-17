package com.bank.banking.config;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        // Only ACCESS tokens may authenticate a request. A REFRESH token
        // passing this check would let it be used as a long-lived bearer
        // credential, which defeats the purpose of short-lived access tokens.
        if (jwtUtil.validateAccessToken(token)) {
            String email = jwtUtil.extractEmail(token);

            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // Manually building the Authentication object here bypasses
                // Spring Security's DaoAuthenticationProvider, which normally
                // enforces these checks. We must do it ourselves or a
                // disabled/locked/expired account stays usable until its
                // token naturally expires.
                if (userDetails.isEnabled()
                        && userDetails.isAccountNonLocked()
                        && userDetails.isCredentialsNonExpired()) {

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    log.warn("Rejected token for disabled/locked/expired account: {}", email);
                }
            } catch (UsernameNotFoundException e) {
                // User referenced by the token no longer exists (e.g. deleted).
                // Don't let this propagate as an uncaught exception/500 -
                // just leave the request unauthenticated and let the
                // downstream authorization rules return 401/403.
                log.warn("JWT referenced unknown user: {}", email);
            }
        }

        filterChain.doFilter(request, response);
    }
}