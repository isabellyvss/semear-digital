package br.org.semeardigital.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // API sem sessão de navegador; autenticação a cada requisição
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/app.js", "/style.css").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/itens/**").hasRole("COORDENACAO")
                        .requestMatchers("/api/relatorios/**").hasRole("COORDENACAO")
                        .requestMatchers("/api/**").hasAnyRole("COORDENACAO", "VOLUNTARIO")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .headers(h -> h.contentSecurityPolicy(csp -> csp.policyDirectives(
                        "default-src 'self'; script-src 'self'; style-src 'self'; object-src 'none'")));
        return http.build();
    }

    /** Senhas guardadas apenas como hash BCrypt (fator 12). Nunca em texto limpo, MD5 ou SHA-1. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Usuários do MVP lidos de variáveis de ambiente (fora do código). Na próxima iteração,
     * migram para a tabela "usuario" planejada na modelagem.
     */
    @Bean
    public UserDetailsService usuarios(PasswordEncoder encoder,
                                       @Value("${semear.coordenacao.usuario:coordenacao}") String coordUser,
                                       @Value("${semear.coordenacao.senha:troque-esta-senha}") String coordSenha,
                                       @Value("${semear.voluntario.usuario:voluntario}") String volUser,
                                       @Value("${semear.voluntario.senha:troque-esta-senha}") String volSenha) {
        return new InMemoryUserDetailsManager(
                User.withUsername(coordUser).password(encoder.encode(coordSenha)).roles("COORDENACAO").build(),
                User.withUsername(volUser).password(encoder.encode(volSenha)).roles("VOLUNTARIO").build());
    }
}
