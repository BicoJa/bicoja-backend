package com.bicoja.bicoja.vaga;

import com.bicoja.bicoja.vaga.dto.AtualizarStatusVagaDTO;
import com.bicoja.bicoja.vaga.dto.VagaRequestDTO;
import com.bicoja.bicoja.vaga.dto.VagaResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vaga")
public class VagaController {

    private final VagaService vagaService;

    public VagaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    @PostMapping
    public ResponseEntity<Void> criarVaga(
            @RequestBody VagaRequestDTO dto,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        vagaService.criarVaga(dto, idUsuario);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/profissional")
    public ResponseEntity<List<VagaResponseDTO>> buscarVagasPorProfissional(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        List<VagaResponseDTO> vagas =
                vagaService.buscarVagasPorProfissional(idUsuario);

        return ResponseEntity.ok(vagas);
    }

    @GetMapping("/contratante")
    public ResponseEntity<List<VagaResponseDTO>> buscarVagasPorContratante(
            @RequestParam StatusVaga status,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        List<VagaResponseDTO> vagas =
                vagaService.buscarVagasPorContratante(idUsuario, status);

        return ResponseEntity.ok(vagas);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> atualizarStatus(
            @PathVariable Integer id,
            @RequestBody AtualizarStatusVagaDTO dto,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        vagaService.atualizarStatus(id, dto.status(), idUsuario);

        return ResponseEntity.noContent().build();
    }

}