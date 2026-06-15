package esanto.lucas.continumn.service;

import esanto.lucas.continumn.dto.EpisodioDTO;
import esanto.lucas.continumn.dto.SerieDTO;
import esanto.lucas.continumn.model.Categoria;
import esanto.lucas.continumn.model.Serie;
import esanto.lucas.continumn.repository.SerieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class SerieService {

    @Autowired
    private SerieRepository repository;

//----------------------------------------------------------
    private List<SerieDTO> converteDados(List<Serie> lista){
        return lista.stream()
                .map(s -> new SerieDTO(s.getId(), s.getTitulo(), s.getTotalTemp(), s.getAvaliacao(), s.getGenero(), s.getAtores(), s.getSinopse(), s.getPoster()))
                .collect(Collectors.toList());
    }
//----------------------------------------------------------

    public List<SerieDTO> obeterTodasSeries() {
        return converteDados(repository.findAll());
    }

    public List<SerieDTO> obeterTop5Series() {
        return converteDados(repository.findTop5ByOrderByAvaliacaoDesc());
    }

    public List<SerieDTO> obeterLancamentosSeries() {
//        return converteDados(repository.obterLancamentos());
        return converteDados(repository.findTop10ByOrderByLancamentoDesc());
    }

    public SerieDTO obterPorId(Long id){
        Optional<Serie> serie = repository.findById(id);

        if(serie.isPresent()){
            Serie s = serie.get();
            return new SerieDTO(s.getId(), s.getTitulo(), s.getTotalTemp(), s.getAvaliacao(), s.getGenero(), s.getAtores(), s.getSinopse(), s.getPoster());
        }
        return null;

    }

    public List<EpisodioDTO> obterTodasTemporadas(Long id){
        Optional<Serie> serie = repository.findById(id);

        if(serie.isPresent()){
            Serie s = serie.get();
            return s.getEpisodios().stream()
                    .map(e -> new EpisodioDTO(e.getTemporada(), e.getNumeroEpisodio(), e.getTitulo()))
                    .collect(Collectors.toList());
        }
        return null;

    }

    public List<EpisodioDTO> obterTemporadaPorNumero(Long id, Integer numero){
        return repository.obterTemporadaPorNumero(id, numero).stream()
                .map(e -> new EpisodioDTO(e.getTemporada(), e.getNumeroEpisodio(), e.getTitulo()))
                .collect(Collectors.toList());
    }

    public List<SerieDTO> obterPorGenero(String categoria){
        Categoria categoria1 = Categoria.fromPortugues(categoria);
        return converteDados(repository.findByGenero(categoria1));
    }

    public List<EpisodioDTO> obterTopEpisodios(Long id){
        return repository.obterTopEpisodios(id).stream()
                .map(e -> new EpisodioDTO(e.getTemporada(), e.getNumeroEpisodio(), e.getTitulo()))
                .collect(Collectors.toList());
    }


}
