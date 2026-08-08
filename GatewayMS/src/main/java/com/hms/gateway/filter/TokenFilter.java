package com.hms.gateway.filter;


import org.springframework.http.HttpMethod;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;


@Component
public class  TokenFilter extends AbstractGatewayFilterFactory<TokenFilter.Config> {
    private static final String SECRET = "ccc8ebd652ecbac0269dcb8590f533ace119bc3188e44ea260f7598d98f42e061665dc96cdca5c094f441c95609bb49e1e21e29ea7839375e288587f6fef6acc";


    public TokenFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return ((exchange, chain) ->
        {

            String path = exchange.getRequest().getPath().toString();

            if (path.equals("/user/login") || path.equals("/user/register") || path.startsWith("*/media") ) {

                return chain.filter(exchange.mutate().request(r -> r.header("X-Secret-Key", "SECRET")).build());
            }

            HttpHeaders header = exchange.getRequest().getHeaders();
            {
                if (!header.containsKey(HttpHeaders.AUTHORIZATION)) {
                    throw new RuntimeException("Authorization header is missing");
                }
                String authHeader = header.getFirst(HttpHeaders.AUTHORIZATION);
                if (authHeader == null || !authHeader.startsWith("Bearer")) {
                    throw new RuntimeException("Authorization header is invalid");
                }

                String token = authHeader.substring(7);
                try {

                    Claims claims = Jwts.parser()
                            .setSigningKey(SECRET).parseClaimsJws(token).getBody();

                    exchange = exchange.mutate()
                            .request(r -> r.header("X-Secret-Key", "SECRET"))
                            .build();
                } catch (Exception e) {

                    {
                        throw new RuntimeException("Token is invalid");
                    }

                }
                return chain.filter(exchange);
            }
        });
    }

    public static class Config {

    }
}
