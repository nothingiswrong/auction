package com.auction.controllers.auth;

import com.auction.services.auth.CustomUserDetails;
import com.auction.services.auth.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class JwtFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var tokenHeader = request.getHeader("Authorization");
        log.info(tokenHeader);
        if (tokenHeader == null || !tokenHeader.startsWith("Bearer")) {
            filterChain.doFilter(request, response);
            return;
        }
        var token = tokenHeader.substring(7);
        CustomUserDetails userDetails;
        try {
            userDetails = jwtUtils.getUserDetails(token);
        } catch (IllegalArgumentException e) {
            filterChain.doFilter(request, response);
            log.info("EXCEPT", e.getMessage());
            return;
        }
        var authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info(authentication.getName());
        filterChain.doFilter(request, response);
    }
}
