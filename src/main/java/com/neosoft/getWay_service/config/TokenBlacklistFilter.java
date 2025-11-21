package com.neosoft.getWay_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Map;

@Component
public class TokenBlacklistFilter implements WebFilter {

    @Value("${auth.service.url}")
    private String authServiceUrl;

    private final WebClient webClient = WebClient.builder().build();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);

            // Extract jti without verification
            String jti = null;
            try {
                com.nimbusds.jwt.SignedJWT signed = com.nimbusds.jwt.SignedJWT.parse(token);
                jti = signed.getJWTClaimsSet().getJWTID();
            } catch (Exception ignored) {}

            if (jti != null) {
                String url = authServiceUrl + "/api/auth/check-blacklist?jti=" + jti;

                return webClient.get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(Map.class)
                        .flatMap(resp -> {
                            if (Boolean.TRUE.equals(resp.get("blacklisted"))) {
                                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                                exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                                return exchange.getResponse()
                                        .writeWith(Mono.just(exchange.getResponse()
                                                .bufferFactory()
                                                .wrap("{\"error\":\"token_blacklisted\"}".getBytes())
                                        ));
                            }
                            return chain.filter(exchange);
                        });
            }
        }

        return chain.filter(exchange);
    }
}
