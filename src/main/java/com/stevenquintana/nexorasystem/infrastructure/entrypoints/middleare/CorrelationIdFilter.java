package com.stevenquintana.nexorasystem.infrastructure.entrypoints.middleare;

import com.stevenquintana.nexorasystem.infrastructure.entrypoints.util.Keys;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String messageId = exchange.getRequest().getHeaders().getFirst(Keys.MESSAGE_ID);
        if (messageId == null || messageId.isBlank()) {
            messageId = UUID.randomUUID().toString();
        }

        return chain.filter(exchange)
                .contextWrite(Context.of(Keys.MESSAGE_ID, messageId));
    }
}
