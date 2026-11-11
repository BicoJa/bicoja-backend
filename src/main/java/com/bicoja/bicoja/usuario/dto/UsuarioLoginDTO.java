package com.bicoja.bicoja.usuario.dto;

import jakarta.validation.constraints.NotBlank;

public record UsuarioLoginDTO(

        @NotBlank(message = "O CPF é obrigatório.")
        String cpf,

        @NotBlank(message = "A senha é obrigatória.")
        String senha

) {}