package com.clinic.filter;

import com.clinic.model.User;
import com.clinic.model.enums.UserRole;
import com.clinic.service.AuthService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

/**
 * Filtre d'authentification et d'autorisation
 */
@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {"/api/*"})
public class AuthenticationFilter implements Filter {

    private AuthService authService;

    // Endpoints publics (pas besoin d'authentification)
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/api/auth/login",
            "/api/auth/logout",
            "/api/patient/register"
    );

    // Mapping des rôles aux endpoints
    private static final Map<String, List<UserRole>> ENDPOINT_ROLES = new HashMap<>();

    static {
        ENDPOINT_ROLES.put("/api/admin", Collections.singletonList(UserRole.ADMINISTRATOR));
        ENDPOINT_ROLES.put("/api/doctor", Collections.singletonList(UserRole.DOCTOR));
        ENDPOINT_ROLES.put("/api/receptionist", Collections.singletonList(UserRole.RECEPTIONIST));
        ENDPOINT_ROLES.put("/api/patient", Collections.singletonList(UserRole.PATIENT));
    }

    @Override
    public void init(FilterConfig filterConfig) {
        this.authService = new AuthService();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String method = httpRequest.getMethod();

        // ✅ path بدون contextPath (بدون /ClinicManagementSystem)
        String uri = httpRequest.getRequestURI();                 // /ClinicManagementSystem/api/auth/login
        String ctx = httpRequest.getContextPath();                // /ClinicManagementSystem
        String path = uri.substring(ctx.length());                // /api/auth/login

        // ✅ CORS (بسيط) + السماح بـ OPTIONS
        addCorsHeaders(httpResponse);

        if ("OPTIONS".equalsIgnoreCase(method)) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // ✅ endpoints publics
        if (isPublicEndpoint(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Extraire le token
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendUnauthorizedResponse(httpResponse, "Token d'authentification manquant");
            return;
        }

        String token = authHeader.substring(7);

        // Valider le token
        if (!authService.validateToken(token)) {
            sendUnauthorizedResponse(httpResponse, "Token invalide ou expiré");
            return;
        }

        // Récupérer l'utilisateur
        User user = authService.getUserFromToken(token);
        if (user == null) {
            sendUnauthorizedResponse(httpResponse, "Utilisateur non trouvé");
            return;
        }

        // Autorisations
        if (!hasAccess(path, user.getRole())) {
            sendForbiddenResponse(httpResponse, "Accès refusé");
            return;
        }

        // إضافة userId و userRole كـ headers عبر HttpServletRequestWrapper
        // حتى يمكن قراءتهما بـ @HeaderParam("userId") في REST resources
        final String userId = user.getId();
        final String userRole = user.getRole().name();

        HttpServletRequestWrapper wrappedRequest = new HttpServletRequestWrapper(httpRequest) {
            @Override
            public String getHeader(String name) {
                if ("userId".equalsIgnoreCase(name)) return userId;
                if ("userRole".equalsIgnoreCase(name)) return userRole;
                return super.getHeader(name);
            }

            @Override
            public Enumeration<String> getHeaders(String name) {
                if ("userId".equalsIgnoreCase(name))
                    return Collections.enumeration(Collections.singletonList(userId));
                if ("userRole".equalsIgnoreCase(name))
                    return Collections.enumeration(Collections.singletonList(userRole));
                return super.getHeaders(name);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                List<String> names = Collections.list(super.getHeaderNames());
                names.add("userId");
                names.add("userRole");
                return Collections.enumeration(names);
            }
        };

        chain.doFilter(wrappedRequest, response);
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private boolean hasAccess(String path, UserRole userRole) {
        for (Map.Entry<String, List<UserRole>> entry : ENDPOINT_ROLES.entrySet()) {
            if (path.startsWith(entry.getKey())) {
                return entry.getValue().contains(userRole);
            }
        }
        return true;
    }

    private void sendUnauthorizedResponse(HttpServletResponse response, String message)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"success\": false, \"message\": \"" + message + "\"}");
    }

    private void sendForbiddenResponse(HttpServletResponse response, String message)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write("{\"success\": false, \"message\": \"" + message + "\"}");
    }

    private void addCorsHeaders(HttpServletResponse response) {
        // إذا عندك CORSFilter منفصل، يمكنك حذف هذا الجزء
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
    }

    @Override
    public void destroy() {
    }
}
