package com.bicoja.bicoja.profissional;

import com.bicoja.bicoja.profissional.dto.CriarProfissionalDTO;

import com.bicoja.bicoja.profissional.dto.ProfissionalAvaliacaoDTO;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profissional")
@RequiredArgsConstructor
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    @PostMapping("/perfil")
    public ResponseEntity<Void> criarPerfil(
            @RequestBody CriarProfissionalDTO dto,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        profissionalService.criarPerfil(dto, idUsuario);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/perfil/habilidades")
    public ResponseEntity<Void> atualizarHabilidades(
            @RequestBody CriarProfissionalDTO dto,
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        profissionalService.atualizarHabilidades(dto, idUsuario);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/perfil/existe")
    public ResponseEntity<Boolean> possuiPerfil(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        boolean existe = profissionalService.possuiPerfil(idUsuario);

        return ResponseEntity.ok(existe);
    }

    @GetMapping("/perfil")
    public ResponseEntity<ProfissionalAvaliacaoDTO> buscarAvaliacao(
            Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        return ResponseEntity.ok(
                profissionalService.buscarAvaliacao(idUsuario)
        );
    }
}