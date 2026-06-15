package esanto.lucas.continumn.repository;

import esanto.lucas.continumn.model.Categoria;
import esanto.lucas.continumn.model.Episodio;
import esanto.lucas.continumn.model.Serie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SerieRepository extends JpaRepository<Serie, Long> {
    Optional<Serie> findByTituloContainingIgnoreCase(String nomeSerie);

    List<Serie> findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(String nomeAtor, Double avaliacao);

    List<Serie> findTop5ByOrderByAvaliacaoDesc();

    List<Serie> findByGenero(Categoria categoria);

    List<Serie> findByTotalTempLessThanEqualAndAvaliacaoGreaterThanEqual(int maxTemp, double minAvalia);

    @Query(value = "select s from Serie s WHERE s.totalTemp <= :maxTemp AND s.avaliacao >= :minAvalia")
    List<Serie> seriesPorTemporadaEAvaliacao(int maxTemp, double minAvalia);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE e.titulo ILIKE %:trecho%")//%contains%
    List<Episodio> episodioPorTrecho(String trecho);

    @Query(value = "SELECT e FROM Serie s JOIN s.episodios e WHERE s  = :serie ORDER BY e.avaliacao  DESC LIMIT 5")
    List<Episodio> procuraTopEps(Serie serie);

    @Query(value = "SELECT e FROM Serie s JOIN s.episodios e WHERE s  = :serie AND YEAR(e.dataLancamento) >= :ano")
    List<Episodio> episodiosPorAno(Serie serie, int ano);

//    @Query("SELECT s FROM Serie s " +
//            "JOIN s.episodios e " +
//            "GROUP BY s " +
//            "ORDER BY MAX(e.dataLancamento) DESC LIMIT 5")
//    List<Serie> obterLancamentos();
    List<Serie> findTop10ByOrderByLancamentoDesc();

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s.id = :id AND e.temporada = :numero")
    List<Episodio> obterTemporadaPorNumero(Long id, Integer numero);

    @Query("SELECT e FROM Serie s JOIN s.episodios e WHERE s.id = :id ORDER BY e.avaliacao LIMIT 5")
    List<Episodio> obterTopEpisodios(Long id);
}

