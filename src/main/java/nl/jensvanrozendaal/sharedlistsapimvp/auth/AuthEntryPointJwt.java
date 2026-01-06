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

        boolean matched = false;

        for (RequestMappingHandlerMapping mapping : handlerMappings) {
            try {
                HandlerExecutionChain chain = mapping.getHandler(request);
                if (chain != null) {
                    Object handler = chain.getHandler();

                    // Only consider handlers that belong to the application's base package as real endpoints.
                    boolean isAppHandler = false;
                    if (handler instanceof HandlerMethod hm) {
                        Class<?> beanType = hm.getBeanType();
                        String pkg = (beanType.getPackage() != null) ? beanType.getPackage().getName() : "";
                        if (pkg.startsWith(APP_BASE_PACKAGE)) {
                            isAppHandler = true;
                        }
                    } else {
                        // for non-HandlerMethod handlers, check class package name
                        String name = handler.getClass().getName();
                        if (name != null && name.startsWith(APP_BASE_PACKAGE)) {
                            isAppHandler = true;
                        }
                    }

                    if (!isAppHandler) {
                        logger.trace("Ignoring non-application handler {} for request {} {}", handler, method, path);
                        continue; // ignore framework or external handlers
                    }

                    matched = true;
                    if (logger.isDebugEnabled()) {
                        logger.debug("Mapping matched for path='{}' method='{}'. Handler: {}", path, method, handler);
                    }
                    break;
                }
            } catch (Exception e) {
                // mapping.getHandler may throw when trying to match; ignore and continue with next mapping
                logger.trace("Handler mapping {} threw when checking request {} {}: {}", mapping, method, path, e.toString());
            }
        }

        if (!matched) {
            logger.debug("No matching controller mapping for path='{}' method='{}' -> returning 404", path, method);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "404 Not Found");
        } else {
            logger.debug("Controller mapping exists for path='{}' method='{}' -> returning 401", path, method);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "401 Unauthorized");
        }
    }
}
