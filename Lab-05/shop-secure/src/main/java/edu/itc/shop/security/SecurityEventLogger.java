package edu.itc.shop.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.aopalliance.intercept.MethodInvocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.security.authorization.method.MethodInvocationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SecurityEventLogger {

    private static final Logger log = LoggerFactory.getLogger("SECURITY");

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        if (auth instanceof JwtAuthenticationToken) {
            // every API call with a valid token: keep it out of the normal log
            log.debug("token.ok user={}", clean(auth.getName()));
            return;
        }
        log.info("login.ok user={} type={}", clean(auth.getName()), auth.getClass().getSimpleName());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        if (event.getException() instanceof ProviderNotFoundException) {
            return;   // internal: a manager without a provider for this token type, not a real failure
        }
        Authentication auth = event.getAuthentication();
        String reason = event.getException().getClass().getSimpleName();
        if (auth instanceof BearerTokenAuthenticationToken) {
            // the "name" of a bearer token is the token itself: a credential, never log it
            log.warn("token.rejected reason={}", reason);
            return;
        }
        log.warn("login.failed user={} reason={}", clean(auth.getName()), reason);
    }

    @EventListener
    public void onDenied(AuthorizationDeniedEvent<?> event) {
        Authentication auth = event.getAuthentication().get();
        String user = auth == null ? "anonymous" : clean(auth.getName());
        log.warn("access.denied user={} object={}", user, describe(event.getSource()));
    }

    private static String describe(Object object) {
        if (object instanceof MethodInvocationResult result) {
            object = result.getMethodInvocation();
        }
        if (object instanceof MethodInvocation invocation) {
            String args = Arrays.stream(invocation.getArguments())
                    .map(String::valueOf).collect(Collectors.joining(","));
            return invocation.getMethod().getDeclaringClass().getSimpleName() + "."
                    + invocation.getMethod().getName() + "(" + clean(args) + ")";
        }
        if (object instanceof HttpServletRequest request) {
            return request.getMethod() + " " + clean(request.getRequestURI());
        }
        return object.getClass().getSimpleName();
    }

    // user-controlled text (usernames, URIs) must not be able to forge extra log lines
    private static String clean(String value) {
        if (value == null) {
            return "-";
        }
        String oneLine = value.replaceAll("[\\r\\n\\t]", "_");
        return oneLine.length() > 64 ? oneLine.substring(0, 64) + "..." : oneLine;
    }
}