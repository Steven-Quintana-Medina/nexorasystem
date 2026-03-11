package com.stevenquintana.nexorasystem.infrastructure.entrypoints.router;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

import com.stevenquintana.nexorasystem.infrastructure.entrypoints.handler.user.UserHandler;

@Configuration
public class UserRouter {
    @Bean
    public RouterFunction<ServerResponse> routerFunction(UserHandler userHandler){
        return route(POST("/user"), userHandler::save)
                .andRoute(GET("/user/{id}"), userHandler::getUserById);
    }
}
