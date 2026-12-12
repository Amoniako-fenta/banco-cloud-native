package cl.bancocloud.bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;

/**
 * RestClient por microservicio. Reenvía el mismo Bearer token validado por el BFF
 * para que cada microservicio también pueda validar el JWT recibido.
 */
@Configuration
public class RestClientConfig {

    private RestClient.Builder builder(String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor((request, body, execution) -> {
                    Authentication authentication =
                            SecurityContextHolder.getContext().getAuthentication();
                    if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
                        request.getHeaders().setBearerAuth(
                                jwtAuthentication.getToken().getTokenValue());
                    }
                    return execution.execute(request, body);
                });
    }

    @Bean
    public RestClient usuariosRestClient(
            @Value("${bancocloud.usuarios.url}") String baseUrl) {
        return builder(baseUrl).build();
    }

    @Bean
    public RestClient sucursalesRestClient(
            @Value("${bancocloud.sucursales.url}") String baseUrl) {
        return builder(baseUrl).build();
    }

    @Bean
    public RestClient cajerosRestClient(
            @Value("${bancocloud.cajeros.url}") String baseUrl) {
        return builder(baseUrl).build();
    }
}
