package io.backend.demo.controller.filter;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.backend.demo.model.error.ApiErrorResponse;
import io.backend.demo.model.error.ErrorResponse;
import io.backend.demo.utils.constants.SecurityConstants;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.jetbrains.annotations.NotNull;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class JWTTokenValidatorFilter extends OncePerRequestFilter {

    public static final List<String> EXCLUDED_PATHS = List.of(
            "/health",
            "/actuator/**",
            "/swagger-ui/**",
            "/redoc.html/**",
            "/api-docs/**",
            "/api-docs**",
            "/api/v1/users/login",
            "/api/v1/users/onboarding/data",
            "/api/v1/users/register",
            "/api/v1/users/forgotPassword",
            "/api/v1/users/resetPassword",
            "/api/v1/users/verifyPasswordResetOTP",
            "/api/v1/users/checkIfEmailDoesNotExist",
            "/api/v1/internal/users/profile/ids"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) throws BadCredentialsException, IOException, ServletException {
        String jwt = request.getHeader(SecurityConstants.JWT_HEADER);
        if (null != jwt  && jwt.startsWith("Bearer ")) {
            try {
                jwt = jwt.substring(7);
                SecretKey key = Keys.hmacShaKeyFor(
                        SecurityConstants.JWT_KEY.getBytes(StandardCharsets.UTF_8));

                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(jwt)
                        .getPayload();
                String username = String.valueOf(claims.get("username"));
                String authorities = (String) claims.get("authorities");

                Authentication auth = new UsernamePasswordAuthenticationToken(username, null,
                        AuthorityUtils.commaSeparatedStringToAuthorityList(authorities));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                ErrorResponse errorResponse = new ErrorResponse(
                        "Invalid JWT token",
                        HttpServletResponse.SC_UNAUTHORIZED,
                        ApplicationErrorCode.INVALID_JWT_TOKEN,
                        "Invalid or expired session, please login again",
                        Collections.emptyMap()
                );

                ApiErrorResponse apiErrorResponse = new ApiErrorResponse(errorResponse);

                ObjectMapper objectMapper = new ObjectMapper();
                String jsonResponse = objectMapper.writeValueAsString(apiErrorResponse);

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(jsonResponse);
                return;
            }

        }
        filterChain.doFilter(request, response);
    }

    /**
     * Matches the request path against a pattern with wildcards.
     *
     * @param path    The request path to check.
     * @param pattern The pattern to match, where '*' is treated as a wildcard.
     * @return True if the path matches the pattern, otherwise false.
     */
    private boolean pathMatches(String path, String pattern) {
        String regex = pattern.replace("**", ".*").replace("*", "[^/]*");
        return path.matches(regex);
    }

}
