package com.bicoja.bicoja.usuario.dto;

public record UsuarioLoginResponseDTO(
        String token,
        String tipo,
        UsuarioResponseDTO usuario
) {}