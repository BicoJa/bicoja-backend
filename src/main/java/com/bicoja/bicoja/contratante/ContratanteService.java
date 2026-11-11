package com.bicoja.bicoja.contratante;

import com.bicoja.bicoja.usuario.UsuarioEntity;
import com.bicoja.bicoja.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ContratanteService {

    private final ContratanteRepository contratanteRepository;
    private final UsuarioRepository usuarioRepository;

    public ContratanteService(
            ContratanteRepository contratanteRepository,
            UsuarioRepository usuarioRepository) {
        this.contratanteRepository = contratanteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void criarPerfilSeNaoExistir(Integer idUsuario) {

        if (contratanteRepository.existsById(idUsuario)) {
            return;
        }

        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        ContratanteEntity contratante = new ContratanteEntity();

        // O @MapsId utilizará o ID do usuário associado.
        contratante.setUsuario(usuario);

        contratanteRepository.save(contratante);
    }
}