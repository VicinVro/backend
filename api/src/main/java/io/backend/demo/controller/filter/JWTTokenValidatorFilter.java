package io.backend.demo.controller.filter;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.backend.demo.model.error.ApiErrorResponse;
import io.backend.demo.model.error.ErrorResponse;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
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
            "/api/v1/users/register",
            "/api/v1/users/forgotPassword",
            "/api/v1/users/resetPassword",
            "/api/v1/users/verifyPasswordResetOTP",
            "/api/v1/users/checkIfEmailDoesNotExist",
            "/api/v1/internal/users/profile/ids"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) throws IOException, ServletException {
        String requestPath = request.getRequestURI();

        // Check if the request path matches any excluded path
        if (EXCLUDED_PATHS.stream().anyMatch(pattern -> pathMatches(requestPath, pattern))) {
            filterChain.doFilter(request, response);
            return;
        }

        // Validate X-User-Id header
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isEmpty()) {
            // Set authentication context
            Authentication auth = new UsernamePasswordAuthenticationToken(
                    userId, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(auth);
        } else {
            ErrorResponse errorResponse = new ErrorResponse(
                    "Missing X-User-Id header",
                    HttpServletResponse.SC_UNAUTHORIZED,
                    ApplicationErrorCode.INVALID_JWT_TOKEN,
                    "Unauthorized request, please login again",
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
