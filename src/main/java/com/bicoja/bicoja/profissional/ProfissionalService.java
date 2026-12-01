package com.bicoja.bicoja.profissional;

import com.bicoja.bicoja.habilidade.HabilidadeEntity;
import com.bicoja.bicoja.habilidade.HabilidadeRepository;
import com.bicoja.bicoja.profissional.dto.CriarProfissionalDTO;
import com.bicoja.bicoja.profissional.dto.ProfissionalAvaliacaoDTO;
import com.bicoja.bicoja.profissionalhabilidade.ProfissionalHabilidadeEntity;
import com.bicoja.bicoja.profissionalhabilidade.ProfissionalHabilidadeId;
import com.bicoja.bicoja.profissionalhabilidade.ProfissionalHabilidadeRepository;
import com.bicoja.bicoja.usuario.UsuarioEntity;
import com.bicoja.bicoja.usuario.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final UsuarioRepository usuarioRepository;
    private final HabilidadeRepository habilidadeRepository;
    private final ProfissionalHabilidadeRepository profissionalHabilidadeRepository;

    @Transactional
    public void criarPerfil(
            CriarProfissionalDTO dto,
            Integer idUsuario) {

        if (profissionalRepository.existsById(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você já possui um perfil profissional."
            );
        }

        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado."
                ));

        List<HabilidadeEntity> habilidades = validarHabilidades(dto.habilidadesIds());

        ProfissionalEntity profissional = new ProfissionalEntity();

        profissional.setUsuario(usuario);
        profissional.setAvaliacao(null);

        profissional = profissionalRepository.save(profissional);

        List<ProfissionalHabilidadeEntity> vinculos = new ArrayList<>();

        for (HabilidadeEntity habilidade : habilidades) {

            ProfissionalHabilidadeEntity vinculo =
                    new ProfissionalHabilidadeEntity();

            ProfissionalHabilidadeId id = new ProfissionalHabilidadeId(
                    idUsuario,
                    habilidade.getId()
            );

            vinculo.setId(id);
            vinculo.setProfissional(profissional);
            vinculo.setHabilidade(habilidade);

            vinculos.add(vinculo);
        }

        profissionalHabilidadeRepository.saveAll(vinculos);
    }

    @Transactional
    public void atualizarHabilidades(
            CriarProfissionalDTO dto,
            Integer idUsuario) {

        ProfissionalEntity profissional = profissionalRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil profissional não encontrado."
                ));

        List<HabilidadeEntity> habilidades =
                validarHabilidades(dto.habilidadesIds());

        // Remove os vínculos antigos
        profissionalHabilidadeRepository.excluirPorIdUsuario(idUsuario);

        // Cria os novos vínculos
        List<ProfissionalHabilidadeEntity> vinculos = new ArrayList<>();

        for (HabilidadeEntity habilidade : habilidades) {

            ProfissionalHabilidadeEntity vinculo =
                    new ProfissionalHabilidadeEntity();

            ProfissionalHabilidadeId id = new ProfissionalHabilidadeId(
                    idUsuario,
                    habilidade.getId()
            );

            vinculo.setId(id);
            vinculo.setProfissional(profissional);
            vinculo.setHabilidade(habilidade);

            vinculos.add(vinculo);
        }

        profissionalHabilidadeRepository.saveAll(vinculos);
    }

    private List<HabilidadeEntity> validarHabilidades(List<Integer> habilidadesIds) {

        if (habilidadesIds == null || habilidadesIds.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecione pelo menos uma habilidade."
            );
        }

        Set<Integer> idsUnicos = new HashSet<>(habilidadesIds);

        if (idsUnicos.size() != habilidadesIds.size()
                || idsUnicos.contains(null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A lista de habilidades contém IDs inválidos ou duplicados."
            );
        }

        List<HabilidadeEntity> habilidades =
                habilidadeRepository.findAllById(habilidadesIds);

        if (habilidades.size() != habilidadesIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Uma ou mais habilidades não foram encontradas."
            );
        }

        return habilidades;
    }

    public boolean possuiPerfil(Integer idUsuario) {
        return profissionalRepository.existsById(idUsuario);
    }

    public ProfissionalAvaliacaoDTO buscarAvaliacao(Integer idUsuario) {

        ProfissionalEntity profissional = profissionalRepository.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Perfil profissional não encontrado."
                ));

        return new ProfissionalAvaliacaoDTO(profissional.getAvaliacao());
    }
}