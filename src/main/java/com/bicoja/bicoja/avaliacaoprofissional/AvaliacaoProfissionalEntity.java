package com.bicoja.bicoja.avaliacaoprofissional;

import com.bicoja.bicoja.contratacao.ContratacaoEntity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(
        name = "AVALIACAO_PROFISSIONAL",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "id_contratacao")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvaliacaoProfissionalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_contratacao", nullable = false)
    private ContratacaoEntity contratacao;

    @Column(nullable = false)
    private Integer nota;
}