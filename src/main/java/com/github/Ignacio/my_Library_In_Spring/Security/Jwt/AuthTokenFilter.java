package com.github.Ignacio.my_Library_In_Spring.Security.Jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter that intercepts HTTP requests to validate JWT tokens and set
 * authentication in the security context.
 */
@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Autowired
    private JwtUtils utils;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationEntryPoint unauthorizedHandler;

    /**
     * Filters incoming HTTP requests to validate JWT tokens and establish authentication.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param filterChain the filter chain
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String token = parseJwt(request);
        if (token != null && !utils.isValid(token)) {
            logger.warn("Invalid JWT token for request {}", request.getRequestURI());
            SecurityContextHolder.clearContext();
            unauthorizedHandler.commence(request, response,
                    new BadCredentialsException("Invalid JWT token"));
            return;
        }

        try{
            logger.debug("JWT token extracted from Authorization header for request: {}", request.getRequestURI());
            if(token != null){
                String username = utils.getUsernameFromToken(token);
                logger.debug("Token valid. Username extracted: {}", username);

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                logger.debug("UserDetails loaded: {}", userDetails.getUsername());

                UsernamePasswordAuthenticationToken auth = new
                        UsernamePasswordAuthenticationToken(userDetails
                        ,null
                        ,userDetails.getAuthorities());

                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(auth);
                logger.info("Authentication established for user: {}", username);

            }else {
                logger.debug("Missing JWT token for request {}", request.getRequestURI());
            }
        }catch (Exception e ){
            logger.error("Error en JwtFilter: {}", e.getMessage(), e);
        }
        filterChain.doFilter(request,response);
    }

    /**
     * Parses the JWT token from the HTTP request.
     *
     * @param request the HTTP request
     * @return the JWT token if present, otherwise null
     */
    private String parseJwt(HttpServletRequest request){
        return utils.getJwtFromHeader(request);
    }
}
