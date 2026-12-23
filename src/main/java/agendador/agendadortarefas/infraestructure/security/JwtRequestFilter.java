package agendador.agendadortarefas.infraestructure.security;

import agendador.agendadortarefas.business.utils.TokenUtil;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    public JwtRequestFilter(JwtUtil jwtUtil, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain
    ) throws ServletException, IOException {
        log.info("Iniciando filtro de autenticação.");

        String authorizationHeader = TokenUtil.adicionarBearer(
                request.getHeader("Authorization")
        );
        String accessToken = TokenUtil.removerBearer(authorizationHeader);

        if(accessToken != null){
            try{
                final String username = jwtUtil.extractUsername(accessToken); // Busca o e-mail do usuário (e-mail guardado no subject do token)
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.carregarDadosUsuario(
                            username,
                            authorizationHeader
                    );

                    boolean tokenValid = jwtUtil.validateToken(accessToken, username);
                    if(tokenValid){
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    } else{
                        log.warn("Token inválido. Autenticação não realizada.");
                    }
                }
            } catch(JwtException | IllegalArgumentException exception){
                log.warn("Falha na autenticação: token inválido ou malformado. {}", exception.getMessage());
            }
        }

        log.info("Encaminhando requisição para o próximo filtro.");
        chain.doFilter(request, response);
    }
}
