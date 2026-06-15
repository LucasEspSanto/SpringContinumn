package esanto.lucas.continumn.controller;

import esanto.lucas.continumn.dto.EpisodioDTO;
import esanto.lucas.continumn.dto.SerieDTO;
import esanto.lucas.continumn.model.Episodio;
import esanto.lucas.continumn.service.SerieService;
import org.hibernate.annotations.processing.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SerieController {


    @Autowired
    private SerieService service;


    @GetMapping("/series")
    public List<SerieDTO> obterTodasSeries() {
    return service.obeterTodasSeries();
    }

    @GetMapping("/series/top5")
    public List<SerieDTO> obeterTop5() {
        return service.obeterTop5Series();
    }

    @GetMapping("/series/lancamentos")
    public List<SerieDTO> obeterLancamentos() {
        return service.obeterLancamentosSeries();
    }

    @GetMapping("/series/{id}")
    public SerieDTO obterPorId(@PathVariable Long id){
        return service.obterPorId(id);
    }

    @GetMapping("/series/{id}/temporadas/todas")
    public List<EpisodioDTO> obterTodasTempordas(@PathVariable Long id){
        return service.obterTodasTemporadas(id);
    }

    @GetMapping("/series/{id}/temporadas/{numero}")
    public List<EpisodioDTO> obterTodasTempordas(@PathVariable Long id, @PathVariable Integer numero){
        return service.obterTemporadaPorNumero(id, numero);
    }

    @GetMapping("/series/categoria/{categoria}")
    public List<SerieDTO> obterPorCategoria(@PathVariable String categoria){
        return service.obterPorGenero(categoria);
    }

    @GetMapping("/series/{id}/temporadas/top")
    public List<EpisodioDTO> obterTopEps(@PathVariable Long id){
        return service.obterTopEpisodios(id);
    }


}
