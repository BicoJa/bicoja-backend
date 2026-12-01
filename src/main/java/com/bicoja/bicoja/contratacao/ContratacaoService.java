package com.bicoja.bicoja.contratacao;

import java.time.LocalDateTime;
import java.util.List;

import com.bicoja.bicoja.avaliacaoprofissional.AvaliacaoProfissionalRepository;
import com.bicoja.bicoja.contratacao.dto.ContratacaoResponseDTO;
import com.bicoja.bicoja.notificacao.NotificacaoService;
import com.bicoja.bicoja.profissional.ProfissionalEntity;
import com.bicoja.bicoja.vaga.StatusVaga;
import com.bicoja.bicoja.vaga.VagaEntity;

import com.bicoja.bicoja.vaga.VagaRepository;
import com.bicoja.bicoja.vaga.VagaService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ContratacaoService {

    private final ContratacaoRepository contratacaoRepository;
    private final NotificacaoService notificacaoService;
    private final VagaRepository vagaRepository;
    private final VagaService vagaService;
    private final AvaliacaoProfissionalRepository avaliacaoProfissionalRepository;

    @Transactional
    public ContratacaoEntity criar(
            VagaEntity vaga,
            ProfissionalEntity profissional) {

        boolean existe = contratacaoRepository.existeContratacao(
                vaga.getId(),
                profissional.getId_usuario()
        );

        if (existe) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma contratação para este profissional nesta vaga."
            );
        }

        ContratacaoEntity contratacao = new ContratacaoEntity();

        contratacao.setVaga(vaga);
        contratacao.setProfissional(profissional);
        contratacao.setStatus(StatusContratacao.AGUARDANDO_ACEITE);

        return contratacaoRepository.save(contratacao);
    }

    @Transactional(readOnly = true)
    public List<ContratacaoResponseDTO> listarPorProfissional(Integer idUsuario) {

        return contratacaoRepository.buscarPorProfissional(idUsuario)
                .stream()
                .map(ContratacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContratacaoResponseDTO> listarPorProfissionalEStatus(
            Integer idUsuario,
            StatusContratacao status) {

        return contratacaoRepository.buscarPorProfissionalEStatus(idUsuario, status)
                .stream()
                .map(ContratacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContratacaoResponseDTO buscarPorId(
            Integer idContratacao,
            Integer idUsuario) {

        ContratacaoEntity contratacao = buscarContratacao(idContratacao);

        verificarProprietario(contratacao, idUsuario);

        return ContratacaoResponseDTO.fromEntity(contratacao);
    }

    @Transactional
    public ContratacaoResponseDTO atualizarStatus(
            Integer idContratacao,
            Integer idUsuario,
            StatusContratacao novoStatus) {

        ContratacaoEntity contratacao = buscarContratacao(idContratacao);

        verificarProprietario(contratacao, idUsuario);

        if (contratacao.getStatus() != StatusContratacao.AGUARDANDO_ACEITE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta contratação já recebeu uma decisão."
            );
        }

        if (novoStatus != StatusContratacao.ACEITA
                && novoStatus != StatusContratacao.RECUSADA) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Utilize ACEITA ou RECUSADA."
            );
        }

        contratacao.setStatus(novoStatus);

        ContratacaoEntity salva = contratacaoRepository.save(contratacao);

        Integer idContratante = contratacao.getVaga()
                .getContratante()
                .getIdUsuario();

        String mensagem;

        if (novoStatus == StatusContratacao.ACEITA) {
            mensagem = "O profissional "
                    + contratacao.getProfissional().getUsuario().getNome()
                    + " aceitou o contrato da vaga '"
                    + contratacao.getVaga().getTitulo() + "'.";
        } else {
            mensagem = "O profissional "
                    + contratacao.getProfissional().getUsuario().getNome()
                    + " recusou o contrato da vaga '"
                    + contratacao.getVaga().getTitulo() + "'.";
        }

        notificacaoService.criar(idContratante, mensagem);

        return ContratacaoResponseDTO.fromEntity(salva);
    }

    @Transactional
    public ContratacaoResponseDTO concluir(
            Integer idContratacao,
            Integer idUsuario) {

        ContratacaoEntity contratacao = buscarContratacao(idContratacao);

        Integer idContratante = contratacao.getVaga()
                .getContratante()
                .getIdUsuario();

        if (!idContratante.equals(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Somente o contratante responsável pode concluir esta contratação."
            );
        }

        if (contratacao.getStatus() != StatusContratacao.ACEITA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Somente uma contratação aceita pode ser concluída."
            );
        }

        contratacao.setStatus(StatusContratacao.CONCLUIDA);
        contratacao.setDataConclusao(LocalDateTime.now());

        // Encerra a vaga e registra sua data de conclusão
        vagaService.atualizarStatus(
                contratacao.getVaga().getId(),
                StatusVaga.ENCERRADA,
                idUsuario
        );

        ContratacaoEntity salva = contratacaoRepository.save(contratacao);

        Integer idProfissional = contratacao.getProfissional().getId_usuario();

        String mensagem = "A contratação da vaga '"
                + contratacao.getVaga().getTitulo()
                + "' foi marcada como concluída pelo contratante.";

        notificacaoService.criar(idProfissional, mensagem);

        return ContratacaoResponseDTO.fromEntity(salva);
    }

    private ContratacaoEntity buscarContratacao(Integer id) {

        return contratacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Contratação não encontrada."
                ));
    }

    private void verificarProprietario(
            ContratacaoEntity contratacao,
            Integer idUsuario) {

        if (!contratacao.getProfissional().getId_usuario().equals(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para acessar esta contratação."
            );
        }
    }
    @Transactional(readOnly = true)
    public List<ContratacaoResponseDTO> listarPorVaga(
            Integer idVaga,
            Integer idUsuario) {

        // Busca a vaga ou retorna 404.
        VagaEntity vaga = vagaRepository.findById(idVaga)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vaga não encontrada."
                ));

        // Verifica se a vaga pertence ao contratante autenticado.
        if (!vaga.getContratante().getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para acessar estas contratações."
            );
        }

        // Busca as contratações da vaga.
        return contratacaoRepository.buscarPorVaga(idVaga)
                .stream()
                .map(contratacao -> {
                    boolean avaliada = avaliacaoProfissionalRepository
                            .existsByContratacao_Id(contratacao.getId());

                    return ContratacaoResponseDTO.fromEntity(
                            contratacao,
                            avaliada
                    );
                })
                .toList();
    }
}