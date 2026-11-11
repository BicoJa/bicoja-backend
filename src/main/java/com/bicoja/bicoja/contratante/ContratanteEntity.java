package com.bicoja.bicoja.contratante;

import com.bicoja.bicoja.usuario.UsuarioEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CONTRATANTE")
@Data
@NoArgsConstructor
public class ContratanteEntity {

    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_usuario")
    private UsuarioEntity usuario;
}