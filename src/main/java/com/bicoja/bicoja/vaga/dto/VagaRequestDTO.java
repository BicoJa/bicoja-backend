package com.bicoja.bicoja.vaga.dto;

import com.bicoja.bicoja.endereco.Endereco;

public record VagaRequestDTO(
        String habilidade,
        String titulo,
        String descricao,
        Endereco endereco
) {
}