package com.example.demo.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;
    private static final Logger log = LoggerFactory.getLogger(JwtAuthGlobalFilter.class);

    public JwtAuthGlobalFilter(JwtService jwtService) {
        System.out.println("🔥 JwtAuthGlobalFilter CREATED 🔥");
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();
        System.out.println(">>> BEFORE chain, path=" + path);

        if (path.equals("/auth") || path.startsWith("/auth/")) {
            return chain.filter(exchange).doOnSuccess(v -> System.out.println(">>> AFTER chain SUCCESS"))
                    .doOnError(e -> System.out.println(">>> AFTER chain ERROR: " + e.getMessage()));
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring("Bearer ".length());

        if (!jwtService.isTokenValid(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }


        String email = jwtService.extractEmail(token);
        String role = jwtService.extractRole(token);
        String userId = jwtService.extractUserId(token).toString();

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id", userId)
                .header("X-User-Email", email)
                .header("X-User-Role", role)
                .build();
        System.out.println("seiffffsdafuasdfhasf");

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        // run early
        return -10;
    }
}