package com.bicoja.bicoja.avaliacaoprofissional.dto;

import com.bicoja.bicoja.avaliacaoprofissional.AvaliacaoProfissionalEntity;

public record AvaliacaoProfissionalResponseDTO(
        Integer id,
        Integer idContratacao,
        Integer idContratante,
        String nomeContratante,
        Integer idProfissional,
        String nomeProfissional,
        Integer nota
) {

    public static AvaliacaoProfissionalResponseDTO fromEntity(
            AvaliacaoProfissionalEntity avaliacao) {

        return new AvaliacaoProfissionalResponseDTO(
                avaliacao.getId(),
                avaliacao.getContratacao().getId(),
                avaliacao.getContratacao().getVaga()
                        .getContratante().getIdUsuario(),
                avaliacao.getContratacao().getVaga()
                        .getContratante().getUsuario().getNome(),
                avaliacao.getContratacao().getProfissional().getId_usuario(),
                avaliacao.getContratacao().getProfissional()
                        .getUsuario().getNome(),
                avaliacao.getNota()
        );
    }
}