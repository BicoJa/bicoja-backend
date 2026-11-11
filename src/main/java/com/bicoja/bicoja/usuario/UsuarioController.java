package com.bicoja.bicoja.usuario;

import com.bicoja.bicoja.seguranca.JwtService;
import com.bicoja.bicoja.usuario.dto.AlterarSenhaDTO;
import com.bicoja.bicoja.usuario.dto.AlterarTelefoneDTO;
import com.bicoja.bicoja.usuario.dto.UsuarioCadastroDTO;
import com.bicoja.bicoja.usuario.dto.UsuarioLoginDTO;
import com.bicoja.bicoja.usuario.dto.UsuarioLoginResponseDTO;
import com.bicoja.bicoja.usuario.dto.UsuarioResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public UsuarioController(
            UsuarioService usuarioService,
            JwtService jwtService
    ) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrarUsuario(
            @Valid @RequestBody UsuarioCadastroDTO dados
    ) {
        UsuarioEntity usuario = usuarioService.cadastrarUsuario(
                dados.nome(),
                dados.telefone(),
                dados.cpf(),
                dados.senha()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDTO(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<UsuarioLoginResponseDTO> login(
            @Valid @RequestBody UsuarioLoginDTO dados
    ) {
        UsuarioEntity usuario = usuarioService.login(
                dados.cpf(),
                dados.senha()
        );

        String token = jwtService.gerarToken(usuario.getIdUsuario());

        UsuarioLoginResponseDTO resposta = new UsuarioLoginResponseDTO(
                token,
                "Bearer",
                converterParaDTO(usuario)
        );

        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(
            Authentication authentication,
            @Valid @RequestBody AlterarSenhaDTO dados
    ) {
        Integer idUsuario = (Integer) authentication.getPrincipal();

        usuarioService.alterarSenha(
                idUsuario,
                dados.senhaAtual(),
                dados.novaSenha()
        );

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/telefone")
    public ResponseEntity<Void> alterarTelefone(
            Authentication authentication,
            @Valid @RequestBody AlterarTelefoneDTO dados
    ) {
        Integer idUsuario = (Integer) authentication.getPrincipal();

        usuarioService.alterarTelefone(
                idUsuario,
                dados.novoTelefone()
        );

        return ResponseEntity.noContent().build();
    }

    private UsuarioResponseDTO converterParaDTO(UsuarioEntity usuario) {
        return new UsuarioResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNome(),
                usuario.getTelefone(),
                usuario.getCpf()
        );
    }
}