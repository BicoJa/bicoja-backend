package com.bicoja.bicoja.habilidade;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/habilidade")
@RequiredArgsConstructor
public class HabilidadeController {

    private final HabilidadeRepository habilidadeRepository;

    @GetMapping
    public List<HabilidadeEntity> listarTodas() {
        return habilidadeRepository.findAll();
    }
}