package cesar.nataniel.activitiesmanagementbackend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Lista de e-mails autorizados para acesso ao sistema
    private static final List<String> ALLOWED_EMAILS = List.of(
            "amaro.espirito@dcx.ufpb.br",
            "ayla@dcx.ufpb.br"
    );

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Desabilita CSRF pois a API é stateless (usa tokens JWT)
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
            .authorizeHttpRequests(authorize -> authorize
                // Protege todas as rotas de /response/** exigindo ROLE_USER
                .requestMatchers("/response/**").hasRole("USER")
                .anyRequest().permitAll()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );
        return http.build();
    }

    /**
     * Conversor customizado para extrair o e-mail do token JWT do Google e
     * atribuir 'ROLE_USER' apenas se o e-mail constar na lista permitida.
     */
    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        return new Converter<Jwt, AbstractAuthenticationToken>() {
            @Override
            public AbstractAuthenticationToken convert(Jwt jwt) {
                String email = jwt.getClaimAsString("email");
                if (email != null && ALLOWED_EMAILS.contains(email)) {
                    Collection<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
                    return new JwtAuthenticationToken(jwt, authorities);
                }
                // Retorna token sem permissões, o que fará com que o Spring Security bloqueie
                // as rotas restritas com HTTP 403 Forbidden.
                return new JwtAuthenticationToken(jwt, Collections.emptyList());
            }
        };
    }
}
