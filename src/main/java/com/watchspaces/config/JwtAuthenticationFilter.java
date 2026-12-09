
package com.watchspaces.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

        private final SecretKey signingKey;

        public JwtAuthenticationFilter(
                        @Value("${app.jwt.secret}") String secret) {

                this.signingKey = Keys.hmacShaKeyFor(
                                Base64.getDecoder().decode(secret));
        }

        @Override
        protected void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain)
                        throws ServletException, IOException {

                String header = request.getHeader("Authorization");

                if (header != null && header.startsWith("Bearer ")) {

                        String token = header.substring(7);

                        try {
                                Claims claims = Jwts.parser()
                                                .verifyWith(signingKey)
                                                .build()
                                                .parseSignedClaims(token)
                                                .getPayload();

                                String email = claims.getSubject();
                                String role = claims.get("role", String.class);

                                if (email == null || role == null) {
                                        throw new IllegalArgumentException(
                                                        "Required JWT claims are missing");
                                }

                                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                                email,
                                                null,
                                                List.of(
                                                                new SimpleGrantedAuthority(
                                                                                "ROLE_" + role)));

                                SecurityContextHolder.getContext()
                                                .setAuthentication(authentication);

                        } catch (JwtException | IllegalArgumentException ex) {

                                // Temporary debugging: inspect the actual JWT error.
                                ex.printStackTrace();

                                SecurityContextHolder.clearContext();

                                response.sendError(
                                                HttpServletResponse.SC_UNAUTHORIZED,
                                                "Invalid or expired token");

                                return;
                        }
                }

                filterChain.doFilter(request, response);
        }
}
