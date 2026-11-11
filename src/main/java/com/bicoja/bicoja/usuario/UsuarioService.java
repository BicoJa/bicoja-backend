package com.bicoja.bicoja.usuario;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public UsuarioEntity cadastrarUsuario(
            String nome,
            String telefone,
            String cpf,
            String senha
    ) {
        if (usuarioRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("Este CPF já está cadastrado.");
        }

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNome(nome);
        usuario.setTelefone(telefone);
        usuario.setCpf(cpf);
        usuario.setSenha(passwordEncoder.encode(senha));

        return usuarioRepository.save(usuario);
    }

    public UsuarioEntity login(String cpf, String senha) {
        UsuarioEntity usuario = usuarioRepository.findByCpf(cpf)
                .orElseThrow(() ->
                        new IllegalArgumentException("CPF ou senha incorretos.")
                );

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new IllegalArgumentException("CPF ou senha incorretos.");
        }

        return usuario;
    }

    @Transactional
    public void alterarSenha(
            Integer idUsuario,
            String senhaAtual,
            String novaSenha
    ) {
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void alterarTelefone(
            Integer idUsuario,
            String novoTelefone
    ) {
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        usuario.setTelefone(novoTelefone);
        usuarioRepository.save(usuario);
    }
}