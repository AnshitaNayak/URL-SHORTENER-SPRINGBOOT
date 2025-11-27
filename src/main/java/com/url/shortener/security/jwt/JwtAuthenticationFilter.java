package com.url.shortener.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// this class makes sure that every request has JWT Token
// Spring Security doesn't automatically include this filter so you need to explicitly add it & you are doing it inside WebSecurityConfig.java -> SecurityFilterChain method
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtTokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // Steps to make sure that every request has JWT token :
            // 1. Get Jwt From Header
            // 2. validate token
            // If Valid Get User details
                // -- 3. get username -> 4. load user -> 5. Set the auth context

            // 1
            String jwt = jwtTokenProvider.getJwtFromHeader(request);

            // 2
            if(jwt !=  null && jwtTokenProvider.validateToken(jwt)){
                // 3
                String username = jwtTokenProvider.getUserNameFromJwtToken(jwt);

                // 4
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if(userDetails != null){
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    // 5
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }catch(Exception e){
            e.printStackTrace();
        }

        filterChain.doFilter(request, response);

    }
}
