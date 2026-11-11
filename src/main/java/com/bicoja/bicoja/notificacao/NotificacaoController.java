package com.bicoja.bicoja.notificacao;

import java.util.List;

import com.bicoja.bicoja.notificacao.dto.NotificacaoResponseDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificacao")
@RequiredArgsConstructor
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    // Lista todas as notificações do usuário autenticado
    @GetMapping
    public ResponseEntity<List<NotificacaoResponseDTO>> listar(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                notificacaoService.listar(idUsuario)
        );
    }

    // Lista notificações não lidas
    @GetMapping("/nao-lidas")
    public ResponseEntity<List<NotificacaoResponseDTO>> listarNaoLidas(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                notificacaoService.listarNaoLidas(idUsuario)
        );
    }

    // Conta notificações não lidas
    @GetMapping("/contar-nao-lidas")
    public ResponseEntity<Long> contarNaoLidas(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                notificacaoService.contarNaoLidas(idUsuario)
        );
    }

    // Marca uma notificação como lida
    @PatchMapping("/{idNotificacao}/lida")
    public ResponseEntity<NotificacaoResponseDTO> marcarComoLida(
            @PathVariable Integer idNotificacao,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                notificacaoService.marcarComoLida(
                        idNotificacao,
                        idUsuario
                )
        );
    }
}