package by.andd3dfx.templateapp.configs;

import by.andd3dfx.templateapp.logging.RequestResponseLoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class RequestResponseLoggingConfig {

    @Bean
    public FilterRegistrationBean<RequestResponseLoggingFilter> requestResponseLoggingFilter(
            @Value("${logging.request-response.include-body:false}") boolean includeResponseBody) {
        var registration = new FilterRegistrationBean<>(
                new RequestResponseLoggingFilter(includeResponseBody));
        // Outermost filter, so the final response status/body is visible after the whole chain.
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
