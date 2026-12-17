package by.andd3dfx.templateapp.logging;

import by.andd3dfx.templateapp.logging.dto.LogMessage;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Logs requests and responses after the whole filter chain has completed, so the final status
 * is recorded even when the container converts an exception into an HTTP 500 response.
 * <p>
 * According to: https://stackoverflow.com/questions/33744875/spring-boot-how-to-log-all-requests-and-responses-with-exceptions-in-single-pl
 */
@Slf4j
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final int MAX_PAYLOAD_LENGTH = 5120;

    private final boolean includeResponseBody;

    public RequestResponseLoggingFilter(boolean includeResponseBody) {
        this.includeResponseBody = includeResponseBody;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        HttpServletResponse responseToUse = includeResponseBody
                && !(response instanceof ContentCachingResponseWrapper)
                ? new ContentCachingResponseWrapper(response)
                : response;

        boolean failed = false;
        try {
            filterChain.doFilter(request, responseToUse);
        } catch (IOException | ServletException | RuntimeException | Error ex) {
            failed = true;
            throw ex;
        } finally {
            log(request, responseToUse, failed);
            if (includeResponseBody && responseToUse instanceof ContentCachingResponseWrapper wrapper) {
                wrapper.copyBodyToResponse();
            }
        }
    }

    private void log(HttpServletRequest request, HttpServletResponse response, boolean failed) {
        var msg = new LogMessage();
        msg.setHttpStatus(failed && response.getStatus() < 400
                ? HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                : response.getStatus());
        msg.setHttpMethod(request.getMethod());
        msg.setPath(request.getRequestURI());
        msg.setClientIp(request.getRemoteAddr());
        msg.setResponse(includeResponseBody && response instanceof ContentCachingResponseWrapper wrapper
                ? getResponsePayload(wrapper)
                : "[hidden]");
        log.info(String.valueOf(msg));
    }

    /**
     * JSON is UTF-8; in {@code finally} the wrapper often still reports ISO-8859-1 via
     * {@link HttpServletResponse#getCharacterEncoding()}.
     */
    private String getResponsePayload(ContentCachingResponseWrapper response) {
        byte[] buf = response.getContentAsByteArray();
        if (buf.length > 0) {
            int length = Math.min(buf.length, MAX_PAYLOAD_LENGTH);
            return new String(buf, 0, length, StandardCharsets.UTF_8);
        }
        return "[unknown]";
    }
}
