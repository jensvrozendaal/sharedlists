package nl.jensvanrozendaal.sharedlistsapimvp.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
public class AuthEntryPointJwt implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(AuthEntryPointJwt.class);

    private final List<RequestMappingHandlerMapping> handlerMappings = new ArrayList<>();
    private static final String APP_BASE_PACKAGE = "nl.jensvanrozendaal.sharedlistsapimvp";

    @Autowired
    public AuthEntryPointJwt(ApplicationContext applicationContext) {
        // collect all RequestMappingHandlerMapping beans (some auto-configurations may expose multiple)
        Collection<RequestMappingHandlerMapping> beans = applicationContext.getBeansOfType(RequestMappingHandlerMapping.class).values();
        this.handlerMappings.addAll(beans);
        logger.debug("AuthEntryPointJwt initialized with {} RequestMappingHandlerMapping beans", this.handlerMappings.size());
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();

        boolean matched = findMatchingHandler(request, path, method);

        sendAppropriateError(response, path, method, matched);
    }

    private boolean findMatchingHandler(HttpServletRequest request, String path, String method) {
        for (RequestMappingHandlerMapping mapping : handlerMappings) {
            Object handler = getHandlerFromMapping(mapping, request, path, method);
            if (handler != null && isApplicationHandler(handler)) {
                logMatchedHandler(path, method, handler);
                return true;
            }
        }
        return false;
    }

    private Object getHandlerFromMapping(RequestMappingHandlerMapping mapping, HttpServletRequest request, String path, String method) {
        try {
            HandlerExecutionChain chain = mapping.getHandler(request);
            if (chain != null) {
                return chain.getHandler();
            }
        } catch (Exception e) {
            logger.trace("Handler mapping {} threw when checking request {} {}: {}", mapping, method, path, e.toString());
        }
        return null;
    }

    private boolean isApplicationHandler(Object handler) {
        if (handler instanceof HandlerMethod hm) {
            return isApplicationHandlerMethod(hm);
        }
        return isApplicationHandlerClass(handler);
    }

    private boolean isApplicationHandlerMethod(HandlerMethod hm) {
        Class<?> beanType = hm.getBeanType();
        String pkg = (beanType.getPackage() != null) ? beanType.getPackage().getName() : "";
        return pkg.startsWith(APP_BASE_PACKAGE);
    }

    private boolean isApplicationHandlerClass(Object handler) {
        String name = handler.getClass().getName();
        boolean isApp = name.startsWith(APP_BASE_PACKAGE);
        if (!isApp) {
            logger.trace("Ignoring non-application handler {}", handler);
        }
        return isApp;
    }

    private void logMatchedHandler(String path, String method, Object handler) {
        if (logger.isDebugEnabled()) {
            logger.debug("Mapping matched for path='{}' method='{}'. Handler: {}", path, method, handler);
        }
    }

    private void sendAppropriateError(HttpServletResponse response, String path, String method, boolean matched) throws IOException {
        if (!matched) {
            logger.debug("No matching controller mapping for path='{}' method='{}' -> returning 404", path, method);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "404 Not Found");
        } else {
            logger.debug("Controller mapping exists for path='{}' method='{}' -> returning 401", path, method);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "401 Unauthorized");
        }
    }
}
