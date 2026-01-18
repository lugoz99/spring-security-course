package com.base.spring_security.config.authorization;

import com.base.spring_security.persistence.entity.security.GrantedPermission;
import com.base.spring_security.persistence.entity.security.Operation;
import com.base.spring_security.persistence.entity.security.User;
import com.base.spring_security.persistence.repository.OperationRepository;
import com.base.spring_security.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;
import java.util.regex.Pattern;

@Component
public class CustomAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private static final Logger log = LoggerFactory.getLogger(CustomAuthorizationManager.class);

    private final OperationRepository operationRepository;
    private final UserService userService;

    // Constructor para inyectar dependencias (mejor que @Autowired en campos)
    public CustomAuthorizationManager(OperationRepository operationRepository, UserService userService) {
        this.operationRepository = operationRepository;
        this.userService = userService;
    }

    // Método principal que decide si conceder o denegar acceso
    @Override
    public @Nullable AuthorizationResult authorize(Supplier<? extends @Nullable Authentication> authenticationSupplier,
                                                   RequestAuthorizationContext object) {

        // Valida que el contexto no sea null
        if (object == null) {
            log.error("RequestAuthorizationContext es null");
            return new AuthorizationDecision(false);
        }

        // Obtiene el objeto HttpServletRequest
        HttpServletRequest request = object.getRequest();

        // Extrae la URL limpia (sin context path)
        String url = extractUrl(request);

        // Obtiene el método HTTP (GET, POST, PUT, DELETE, etc.)
        String httpMethod = request.getMethod();

        log.debug("Evaluando autorización para: {} {}", httpMethod, url);

        // Verifica si el endpoint es público (no requiere autenticación)
        if (isPublicEndpoint(url, httpMethod)) {
            log.debug("Endpoint público: {} {}", httpMethod, url);
            return new AuthorizationDecision(true);
        }

        // Obtiene la autenticación del usuario desde el Supplier
        Authentication authentication = authenticationSupplier.get();

        // Verifica si el usuario tiene permisos para acceder
        boolean isGranted = isGranted(url, httpMethod, authentication);

        return new AuthorizationDecision(isGranted);
    }

    // Verifica si el usuario autenticado tiene permisos para el endpoint
    private boolean isGranted(String url, String httpMethod, Authentication authentication) {

        // Válida que la autenticación exista, esté autenticada y sea del tipo esperado
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication instanceof UsernamePasswordAuthenticationToken)) {
            log.warn("Usuario no autenticado o credenciales inválidas");
            throw new AuthenticationCredentialsNotFoundException("User not logged in");
        }

        // Obtiene todas las operaciones permitidas para este usuario desde BD
        List<Operation> userOperations = obtainUserOperations(authentication);

        // Verifica si alguna operación del usuario coincide con el request actual
        boolean isGranted = userOperations.stream()
                .anyMatch(operation -> matchesOperation(operation, url, httpMethod));

        // Registra el resultado en logs
        if (isGranted) {
            log.debug("Acceso concedido a '{}': {} {}", authentication.getName(), httpMethod, url);
        } else {
            log.warn("Acceso denegado - Usuario '{}' sin permisos: {} {}",
                    authentication.getName(), httpMethod, url);
        }

        return isGranted;
    }

    // Obtiene las operaciones permitidas para el usuario consultando la BD
    private List<Operation> obtainUserOperations(Authentication authentication) {

        // Convierte la autenticación al tipo concreto
        UsernamePasswordAuthenticationToken authToken = (UsernamePasswordAuthenticationToken) authentication;

        // Extrae el username del principal
        String username = (String) authToken.getPrincipal();

        // Busca el usuario completo en la BD
        User user = userService.findOneByUsername(username)
                .orElseThrow(() -> {
                    log.error("Usuario no encontrado: {}", username);
                    return new AuthenticationCredentialsNotFoundException("User not found: " + username);
                });

        // Navega la estructura: User -> Role -> Permissions -> Operations
        // Retorna la lista de operaciones que el usuario puede ejecutar
        return user.getRole()
                .getGrantedPermissions()
                .stream()
                .map(GrantedPermission::getOperation)
                .toList();
    }

    // Verifica si el endpoint es de acceso público (permit_all = true)
    private boolean isPublicEndpoint(String url, String httpMethod) {
        try {
            // Consulta BD para obtener todas las operaciones públicas
            List<Operation> publicOperations = operationRepository.findByPublicAccess();

            // Verifica si alguna operación pública coincide con la URL y método HTTP
            return publicOperations.stream()
                    .anyMatch(operation -> matchesOperation(operation, url, httpMethod));

        } catch (Exception e) {
            // En caso de error, deniega acceso por seguridad
            log.error("Error al verificar endpoint público {} {}: {}", httpMethod, url, e.getMessage(), e);
            return false;
        }
    }

    // Verifica si una operación coincide con la URL y método HTTP del request
    private boolean matchesOperation(Operation operation, String url, String httpMethod) {

        // Verifica que el método HTTP coincida (GET, POST, etc.)
        if (!operation.getHttpMethod().equalsIgnoreCase(httpMethod)) {
            return false;
        }

        // Obtiene el basePath del módulo ej: "/products"
        String basePath = operation.getModule().getBasePath();

        // Construye el path completo: basePath + path ej: "/products" + "/[0-9]*"
        String fullPath = basePath.concat(operation.getPath());

        // Compila el String en un patrón regex
        Pattern pattern = Pattern.compile(fullPath);

        // Verifica si la URL del request coincide con el patrón
        return pattern.matcher(url).matches();
    }

    // Extrae la URL removiendo el context path de la aplicación
    private String extractUrl(HttpServletRequest request) {
        // Obtiene el context path (ej: "/myapp")
        String contextPath = request.getContextPath();

        // Obtiene la URI completa (ej: "/myapp/products/123")
        String url = request.getRequestURI();

        // Remueve el context path para obtener solo "/products/123"
        url = url.replace(contextPath, "");

        log.debug("URL extraída: {}", url);
        return url;
    }
}