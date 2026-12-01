package com.bicoja.bicoja.contratacao;

import java.util.List;

import com.bicoja.bicoja.contratacao.dto.ContratacaoResponseDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contratacao")
@RequiredArgsConstructor
public class ContratacaoController {

    private final ContratacaoService contratacaoService;

    // Lista todas as contratações do profissional autenticado
    @GetMapping("/profissional")
    public ResponseEntity<List<ContratacaoResponseDTO>> listarPorProfissional(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.listarPorProfissional(idUsuario)
        );
    }

    // Consulta uma contratação específica
    @GetMapping("/{id}")
    public ResponseEntity<ContratacaoResponseDTO> buscarPorId(
            @PathVariable Integer id,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.buscarPorId(id, idUsuario)
        );
    }

    // Profissional aceita ou recusa uma contratação
    @PatchMapping("/{id}/status")
    public ResponseEntity<ContratacaoResponseDTO> atualizarStatus(
            @PathVariable Integer id,
            @RequestParam StatusContratacao status,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.atualizarStatus(
                        id,
                        idUsuario,
                        status
                )
        );
    }

    // Lista contratações do profissional filtradas por status
    @GetMapping("/profissional/status")
    public ResponseEntity<List<ContratacaoResponseDTO>> listarPorProfissionalEStatus(
            @RequestParam StatusContratacao status,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.listarPorProfissionalEStatus(
                        idUsuario,
                        status
                )
        );
    }

    // Contratante conclui uma contratação
    @PatchMapping("/{id}/concluir")
    public ResponseEntity<ContratacaoResponseDTO> concluir(
            @PathVariable Integer id,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.concluir(id, idUsuario)
        );
    }
    @GetMapping("/vaga/{idVaga}")
    public ResponseEntity<List<ContratacaoResponseDTO>> listarPorVaga(
            @PathVariable Integer idVaga,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                contratacaoService.listarPorVaga(idVaga, idUsuario)
        );
    }
}