package com.bicoja.bicoja.habilidade;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HabilidadeService {

    private final HabilidadeRepository habilidadeRepository;

    public List<HabilidadeEntity> listarTodas() {
        return habilidadeRepository.findAll();
    }
}