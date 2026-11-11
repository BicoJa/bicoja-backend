package com.bicoja.bicoja.candidatura;

import java.util.List;

import com.bicoja.bicoja.candidatura.dto.CandidaturaResponseDTO;
import com.bicoja.bicoja.contratacao.ContratacaoService;
import com.bicoja.bicoja.notificacao.NotificacaoService;
import com.bicoja.bicoja.profissional.ProfissionalEntity;
import com.bicoja.bicoja.profissional.ProfissionalRepository;
import com.bicoja.bicoja.vaga.StatusVaga;
import com.bicoja.bicoja.vaga.VagaEntity;
import com.bicoja.bicoja.vaga.VagaRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final ProfissionalRepository profissionalRepository;
    private final VagaRepository vagaRepository;
    private final NotificacaoService notificacaoService;
    private final ContratacaoService contratacaoService;

    // Criar candidatura
    @Transactional
    public CandidaturaResponseDTO criar(
            Integer idVaga,
            Integer idUsuario) {

        VagaEntity vaga = vagaRepository.findById(idVaga)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vaga não encontrada."
                ));

        ProfissionalEntity profissional =
                profissionalRepository.findById(idUsuario)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Perfil profissional não encontrado."
                        ));

        if (vaga.getStatus() != StatusVaga.ABERTA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Não é possível se candidatar a uma vaga que não está aberta."
            );
        }

        if (candidaturaRepository.existeCandidatura(idVaga, idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você já se candidatou a esta vaga."
            );
        }

        CandidaturaEntity candidatura = new CandidaturaEntity();

        candidatura.setVaga(vaga);
        candidatura.setProfissional(profissional);
        candidatura.setStatus(StatusCandidatura.PENDENTE);

        CandidaturaEntity salva = candidaturaRepository.save(candidatura);

        notificacaoService.criar(
                vaga.getContratante().getIdUsuario(),
                profissional.getUsuario().getNome()
                        + " se candidatou à sua vaga: "
                        + vaga.getTitulo()
        );

        return CandidaturaResponseDTO.fromEntity(salva);
    }

    // Listar candidaturas de um profissional
    @Transactional(readOnly = true)
    public List<CandidaturaResponseDTO> listarPorProfissional(
            Integer idUsuario) {

        return candidaturaRepository.buscarPorProfissional(idUsuario)
                .stream()
                .map(CandidaturaResponseDTO::fromEntity)
                .toList();
    }

    // Listar profissionais que se candidataram a uma vaga
    @Transactional(readOnly = true)
    public List<CandidaturaResponseDTO> listarPorVaga(
            Integer idVaga,
            Integer idUsuario) {

        VagaEntity vaga = buscarVaga(idVaga);

        verificarProprietarioDaVaga(vaga, idUsuario);

        return candidaturaRepository.findByVaga_Id(idVaga)
                .stream()
                .map(CandidaturaResponseDTO::fromEntity)
                .toList();
    }

    // Aceitar ou recusar candidatura
    @Transactional
    public CandidaturaResponseDTO atualizarStatus(
            Integer idCandidatura,
            Integer idUsuario,
            StatusCandidatura novoStatus) {

        CandidaturaEntity candidatura =
                candidaturaRepository.findById(idCandidatura)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Candidatura não encontrada."
                        ));

        verificarProprietarioDaVaga(
                candidatura.getVaga(),
                idUsuario
        );

        if (candidatura.getStatus() != StatusCandidatura.PENDENTE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Esta candidatura já foi respondida."
            );
        }

        if (novoStatus != StatusCandidatura.ACEITA &&
                novoStatus != StatusCandidatura.RECUSADA) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Utilize ACEITA ou RECUSADA."
            );
        }

        candidatura.setStatus(novoStatus);

        CandidaturaEntity salva = candidaturaRepository.save(candidatura);

        String mensagem;

        if (novoStatus == StatusCandidatura.ACEITA) {

            // Cria a contratação aguardando a decisão do profissional
            contratacaoService.criar(
                    candidatura.getVaga(),
                    candidatura.getProfissional()
            );

            mensagem = "Sua candidatura para a vaga '"
                    + candidatura.getVaga().getTitulo()
                    + "' foi aceita! Você tem um contrato aguardando sua aprovação.";

        } else {

            // Recusa não gera contratação
            mensagem = "Sua candidatura para a vaga '"
                    + candidatura.getVaga().getTitulo()
                    + "' foi recusada.";
        }

        notificacaoService.criar(
                candidatura.getProfissional().getId_usuario(),
                mensagem
        );

        return CandidaturaResponseDTO.fromEntity(salva);
    }

    // Buscar candidaturas de um profissional por status
    @Transactional(readOnly = true)
    public List<CandidaturaResponseDTO> listarPorProfissionalEStatus(
            Integer idUsuario,
            StatusCandidatura status) {

        return candidaturaRepository
                .buscarPorProfissionalEStatus(idUsuario, status)
                .stream()
                .map(CandidaturaResponseDTO::fromEntity)
                .toList();
    }

    // Cancelar candidatura pelo profissional
    @Transactional
    public CandidaturaResponseDTO cancelar(
            Integer idCandidatura,
            Integer idUsuario) {

        CandidaturaEntity candidatura =
                candidaturaRepository.findById(idCandidatura)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Candidatura não encontrada."
                        ));

        if (!candidatura.getProfissional()
                .getId_usuario().equals(idUsuario)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para cancelar esta candidatura."
            );
        }

        if (candidatura.getStatus() != StatusCandidatura.PENDENTE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Somente candidaturas pendentes podem ser canceladas."
            );
        }

        candidatura.setStatus(StatusCandidatura.CANCELADA);

        CandidaturaEntity salva = candidaturaRepository.save(candidatura);

        return CandidaturaResponseDTO.fromEntity(salva);
    }

    // Buscar candidaturas de uma vaga por status
    @Transactional(readOnly = true)
    public List<CandidaturaResponseDTO> listarPorVagaEStatus(
            Integer idVaga,
            Integer idUsuario,
            StatusCandidatura status) {

        VagaEntity vaga = buscarVaga(idVaga);

        verificarProprietarioDaVaga(vaga, idUsuario);

        return candidaturaRepository
                .buscarPorVagaEStatus(idVaga, status)
                .stream()
                .map(CandidaturaResponseDTO::fromEntity)
                .toList();
    }

    // Buscar vaga ou retornar 404
    private VagaEntity buscarVaga(Integer idVaga) {

        return vagaRepository.findById(idVaga)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vaga não encontrada."
                ));
    }

    // Verificar se o usuário autenticado é dono da vaga
    private void verificarProprietarioDaVaga(
            VagaEntity vaga,
            Integer idUsuario) {

        if (!vaga.getContratante().getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para acessar as candidaturas desta vaga."
            );
        }
    }
}