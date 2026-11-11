package com.bicoja.bicoja.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarTelefoneDTO(

        @NotBlank(message = "O telefone é obrigatório.")
        @Size(max = 20)
        String novoTelefone

) {}