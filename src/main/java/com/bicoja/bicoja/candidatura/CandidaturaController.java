package com.bicoja.bicoja.candidatura;

import java.util.List;

import com.bicoja.bicoja.candidatura.dto.AtualizarStatusCandidaturaDTO;
import com.bicoja.bicoja.candidatura.dto.CandidaturaResponseDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/candidatura")
@RequiredArgsConstructor
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    // Criar candidatura
    @PostMapping
    public ResponseEntity<CandidaturaResponseDTO> criar(
            @RequestParam Integer idVaga,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        CandidaturaResponseDTO resposta =
                candidaturaService.criar(idVaga, idUsuario);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    // Listar candidaturas do profissional autenticado
    @GetMapping("/profissional")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorProfissional(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                candidaturaService.listarPorProfissional(idUsuario)
        );
    }

    // Listar candidaturas recebidas em uma vaga
    @GetMapping("/vaga/{idVaga}")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorVaga(
            @PathVariable Integer idVaga,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                candidaturaService.listarPorVaga(idVaga, idUsuario)
        );
    }

    // Aceitar ou recusar candidatura
    @PatchMapping("/{id}/status")
    public ResponseEntity<CandidaturaResponseDTO> atualizarStatus(
            @PathVariable Integer id,
            @RequestBody AtualizarStatusCandidaturaDTO dto,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        CandidaturaResponseDTO resposta =
                candidaturaService.atualizarStatus(
                        id,
                        idUsuario,
                        dto.status()
                );

        return ResponseEntity.ok(resposta);
    }

    // Listar candidaturas do profissional por status
    @GetMapping("/profissional/status")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorProfissionalEStatus(
            @RequestParam StatusCandidatura status,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                candidaturaService.listarPorProfissionalEStatus(
                        idUsuario,
                        status
                )
        );
    }

    // Listar candidaturas de uma vaga por status
    @GetMapping("/vaga/{idVaga}/status")
    public ResponseEntity<List<CandidaturaResponseDTO>> listarPorVagaEStatus(
            @PathVariable Integer idVaga,
            @RequestParam StatusCandidatura status,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                candidaturaService.listarPorVagaEStatus(
                        idVaga,
                        idUsuario,
                        status
                )
        );
    }

    // Cancelar candidatura pelo profissional
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<CandidaturaResponseDTO> cancelar(
            @PathVariable Integer id,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        CandidaturaResponseDTO resposta =
                candidaturaService.cancelar(id, idUsuario);

        return ResponseEntity.ok(resposta);
    }
}