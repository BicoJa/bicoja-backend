package com.bicoja.bicoja.seguranca;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        System.out.println("==================================");
        System.out.println("REQUISIÇÃO: " + request.getRequestURI());
        System.out.println("AUTHORIZATION PRESENTE: " + (authorizationHeader != null));

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            System.out.println("ERRO: Token não enviado ou formato incorreto.");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {
            System.out.println("TOKEN RECEBIDO: SIM");

            if (!jwtService.validarToken(token)) {
                System.out.println("ERRO: Token inválido ou expirado.");

                responderNaoAutorizado(response);
                return;
            }

            Integer idUsuario = jwtService.extrairIdUsuario(token);

            System.out.println("TOKEN VALIDADO!");
            System.out.println("ID DO USUÁRIO: " + idUsuario);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            idUsuario,
                            null,
                            Collections.emptyList()
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (Exception e) {

            System.out.println("ERRO AO PROCESSAR JWT: " + e.getClass().getSimpleName());
            System.out.println("MENSAGEM: " + e.getMessage());

            SecurityContextHolder.clearContext();
            responderNaoAutorizado(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void responderNaoAutorizado(HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"erro\":\"Token inválido ou expirado.\"}"
        );
    }
}