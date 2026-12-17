package by.andd3dfx.templateapp.logging;

import by.andd3dfx.templateapp.util.MemoryAppender;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestResponseLoggingFilterTest {

    @Test
    void responseBodyIsCopiedToClientUsingUtf8() throws Exception {
        var filter = new RequestResponseLoggingFilter(true);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/ping");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain(new HttpServlet() {
            @Override
            protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                resp.setStatus(200);
                resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
                byte[] body = ("""
                        {"msg":"кириллица","emoji":"🙂"}
                        """).getBytes(StandardCharsets.UTF_8);
                resp.getOutputStream().write(body);
            }
        });

        filter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getContentAsString(StandardCharsets.UTF_8))
                .contains("кириллица")
                .contains("🙂");
    }

    @Test
    void logLineUsesUnknownPlaceholderWhenResponseBodyIsEmpty() throws Exception {
        var filter = new RequestResponseLoggingFilter(true);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/no-body");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain(new HttpServlet() {
            @Override
            protected void service(HttpServletRequest req, HttpServletResponse resp) {
                resp.setStatus(204);
            }
        });

        MemoryAppender memoryAppender = attachAppender();
        try {
            filter.doFilter(request, response, chain);

            assertThat(response.getStatus()).isEqualTo(204);
            assertThat(memoryAppender.getLoggedEvents())
                    .anySatisfy(e -> assertThat(e.getFormattedMessage())
                            .contains("204 GET '/no-body'")
                            .contains("response='[unknown]'"));
        } finally {
            detachAppender(memoryAppender);
        }
    }

    @Test
    void responseBodyIsHiddenWhenDisabled() throws Exception {
        var filter = new RequestResponseLoggingFilter(false);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/private");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<HttpServletResponse> responsePassedToChain = new AtomicReference<>();
        FilterChain chain = (req, resp) -> {
            HttpServletResponse httpResponse = (HttpServletResponse) resp;
            responsePassedToChain.set(httpResponse);
            httpResponse.setStatus(200);
            httpResponse.getOutputStream().write("{\"secret\":\"value\"}".getBytes(StandardCharsets.UTF_8));
        };

        MemoryAppender memoryAppender = attachAppender();
        try {
            filter.doFilter(request, response, chain);

            assertThat(responsePassedToChain.get()).isSameAs(response);
            assertThat(response.getContentAsString(StandardCharsets.UTF_8)).contains("secret");
            assertThat(memoryAppender.getLoggedEvents())
                    .anySatisfy(e -> assertThat(e.getFormattedMessage())
                            .contains("response='[hidden]'")
                            .doesNotContain("secret"));
        } finally {
            detachAppender(memoryAppender);
        }
    }

    @Test
    void logsServerErrorWhenFilterChainThrows() {
        var filter = new RequestResponseLoggingFilter(false);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/boom");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, resp) -> {
            throw new ServletException("boom");
        };

        MemoryAppender memoryAppender = attachAppender();
        try {
            assertThrows(ServletException.class, () -> filter.doFilter(request, response, chain));

            assertThat(memoryAppender.getLoggedEvents())
                    .anySatisfy(e -> assertThat(e.getFormattedMessage())
                            .contains("500 GET '/boom'"));
        } finally {
            detachAppender(memoryAppender);
        }
    }

    private MemoryAppender attachAppender() {
        MemoryAppender memoryAppender = new MemoryAppender();
        memoryAppender.setContext((LoggerContext) LoggerFactory.getILoggerFactory());
        logbackLogger().addAppender(memoryAppender);
        memoryAppender.start();
        return memoryAppender;
    }

    private void detachAppender(MemoryAppender memoryAppender) {
        logbackLogger().detachAppender(memoryAppender);
        memoryAppender.stop();
    }

    private Logger logbackLogger() {
        return (Logger) LoggerFactory.getLogger(RequestResponseLoggingFilter.class);
    }
}
