package com.bicoja.bicoja.contratante;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/contratante")
public class ContratanteController {

    private final ContratanteService contratanteService;

    public ContratanteController(ContratanteService contratanteService) {
        this.contratanteService = contratanteService;
    }

    @PostMapping("/perfil")
    public ResponseEntity<Void> criarPerfil(Authentication authentication) {

        Integer idUsuario = (Integer) authentication.getPrincipal();

        contratanteService.criarPerfilSeNaoExistir(idUsuario);

        return ResponseEntity.noContent().build();
    }
}