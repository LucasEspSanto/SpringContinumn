package esanto.lucas.continumn.controller;

import esanto.lucas.continumn.dto.SerieDTO;
import esanto.lucas.continumn.repository.SerieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class SerieController {
    @Autowired
    private SerieRepository repository;

    @GetMapping("/series")
    public List<SerieDTO> obeterSeries() {
        return repository.findAll().stream()
                .map(s -> new SerieDTO(s.getId(), s.getTitulo(), s.getTotalTemp(), s.getAvaliacao(), s.getGenero(), s.getAtores(), s.getSinopse(), s.getPoster()))
                .collect(Collectors.toList());
    }
    @GetMapping("/series/top5")
    public List<SerieDTO> obeterTop5() {
        return repository.findTop5ByOrderByAvaliacaoDesc().stream()
                .map(s -> new SerieDTO(s.getId(), s.getTitulo(), s.getTotalTemp(), s.getAvaliacao(), s.getGenero(), s.getAtores(), s.getSinopse(), s.getPoster()))
                .collect(Collectors.toList());
    }
    @GetMapping("/series/lancamentos")
    public List<SerieDTO> obeterLancamentos() {
        return repository.findAll().stream()
                .map(s -> new SerieDTO(s.getId(), s.getTitulo(), s.getTotalTemp(), s.getAvaliacao(), s.getGenero(), s.getAtores(), s.getSinopse(), s.getPoster()))
                .collect(Collectors.toList());
    }

}
