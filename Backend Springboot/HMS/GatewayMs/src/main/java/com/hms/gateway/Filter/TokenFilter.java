package com.hms.gateway.Filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import reactor.core.publisher.Mono;

@Component
public class TokenFilter extends AbstractGatewayFilterFactory<TokenFilter.Config> {

    private static final String SECRET =
            "b927d802e3ee0228020aad8fc941edd1599b31a576eed8833413dc798199bbeb966251444b3e5e6b81b48aa1fc829e31118ed1c4771d24eb0525c5aa54aa1d46";

    public TokenFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().toString();

            // ✅ Skip token validation for login, register and profile APIs
            if (path.equals("/user/login") ||
                path.equals("/user/register") ||
                path.startsWith("/profile/")) {

                return chain.filter(exchange);
            }

            HttpHeaders headers = exchange.getRequest().getHeaders();

            // ✅ If no Authorization header → 401 Unauthorized
            if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
                return this.onError(exchange, "Authorization header is missing");
            }

            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return this.onError(exchange, "Authorization header is invalid");
            }

            String token = authHeader.substring(7); // Remove "Bearer "

            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(SECRET)
                        .parseClaimsJws(token)
                        .getBody();

                // ✅ You can forward claims to downstream if needed
                exchange = exchange.mutate()
                        .request(r -> r.header("X-secret-key", "SECRET"))
                        .build();

            } catch (Exception e) {
                return this.onError(exchange, "Token is invalid");
            }

            return chain.filter(exchange);
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    public static class Config {
    }       
}
