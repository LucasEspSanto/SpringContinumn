package esanto.lucas.continumn.service;

import esanto.lucas.continumn.model.*;
import esanto.lucas.continumn.repository.SerieRepository;

import java.sql.DatabaseMetaData;
import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private final String API_KEY = "&apikey=4b7db9dd";
    private final String LINK = "https://www.omdbapi.com/?t=";
    private List<DadosSerie> dadosSeries = new ArrayList<>();
    private List<Serie> series;
    private ConverteDados conv = new ConverteDados();
    private SerieRepository repository;

    private Optional<Serie> seriebt;

    Scanner scanner = new Scanner(System.in);

    public Principal(SerieRepository repository) {
        this.repository = repository;
    }

    public void Menu(){

        while (true){
            System.out.println("Menu:\n " +
                    "1. Serie \n " +
                    "2. Episodio\n " +
                    "3. Listar Series Buscadas\n " +
                    "4. Procurar Serie por Ator\n " +
                    "5. Top 5 series\n " +
                    "6. Procurar por Categoria\n " +
                    "7. Max temporadas e Avaliação\n " +
                    "8. Contem no episodio\n " +
                    "9. Top 5 Episodios\n " +
                    "10. Data lancamento\n " +
                    "> Qualquer outra p/ sair");
            int resposta = scanner.nextInt();
            scanner.nextLine();
            if (resposta == 1){
                DadosSerie();
            }else if(resposta == 2) {
                DadosEpisodio();
            }else if(resposta == 3){
                DadosPesquisados();
            }else if(resposta == 4){
                DadosAtor();
            }else if(resposta == 5){
                DadosTopCinco();
            }else if(resposta == 6){
                DadosPorCategoria();
            }else if(resposta == 7){
                Desafio();
            }else if(resposta == 8){
                DadosTrecho();
            }else if(resposta == 9){
                DadosTopEps();
            }else if(resposta == 11){
                DadosLancamentos();
            }else if(resposta == 10){
                DadosDataLanc();

                }else {break;}

            }

        }



    private DadosSerie getDados() {

        System.out.println("Digite o nome do titulo:");
        String nomeUrl = scanner.nextLine().replace(" ", "+");
        var cApi = new ConsumoAPI();
        var json = cApi.obterDados(LINK + nomeUrl + API_KEY);
        DadosSerie dados = conv.obterDados(json, DadosSerie.class);

        return dados;

    }
    private void DadosSerie() {

            DadosPesquisados();
            var tituloPesquisado = scanner.nextLine();
           /* Optional<Serie> serie = series.stream()//////////
                    .filter(s -> s.getTitulo().toLowerCase().contains(tituloPesquisado.toLowerCase()))// erro
                    .findFirst();*/
            seriebt = repository.findByTituloContainingIgnoreCase(tituloPesquisado);
            if(seriebt.isPresent()){ //-----------
                System.out.println("DS-P");

                var serieE = seriebt.get();
                System.out.println(serieE);

            }else{
                System.out.println("DS-N");
                DadosSerie dados = getDados();
                Serie serieNova = new Serie(dados);
                repository.save(serieNova);
                System.out.println(dados);
            }

        }
    private void DadosEpisodio() {

            DadosPesquisados();
            var tituloPesquisado = scanner.nextLine();

            seriebt = repository.findByTituloContainingIgnoreCase(tituloPesquisado);
        if(seriebt.isPresent()){ //-----------

                var serieE = seriebt.get();

            //DadosSerie dados = getDados();

            List<DadosSerieG> lista = new ArrayList<>();
            var cApi = new ConsumoAPI();

            for (int i = 1; i <= serieE.getTotalTemp(); i++) {
                var json = cApi.obterDados(LINK + serieE.getTitulo().replace(" ","+") + "&season=" + i + API_KEY);
                DadosSerieG dadosTemporada = conv.obterDados(json, DadosSerieG.class);
                lista.add(dadosTemporada);
            }


            List<Episodio> episodios = lista.stream()
                    .flatMap(t -> t.episodios().stream()
                            .map(d -> new Episodio(t.numero(), d))
                    ).collect(Collectors.toList());
            serieE.setEpisodios(episodios);/////////////?
            repository.save(serieE);

            episodios.stream()
                    .forEach(e -> System.out.println("" +
                            " T"+ e.getTemporada()+
                            " E"+e.getNumeroEpisodio()+
                            " "+e.getTitulo()+
                            " | Nota: "+e.getAvaliacao()));

        }else {
                System.out.println("Serie nao encontrada, buscando na API...");
                DadosSerie dados = getDados();
                Serie serieNova = new Serie(dados);
                repository.save(serieNova);//----------*

                List<DadosSerieG> lista = new ArrayList<>();
                var cApi = new ConsumoAPI();

                for (int i = 1; i <= dados.totalTemp(); i++) {
                    var json = cApi.obterDados(LINK + dados.titulo().replace(" ","+") + "&season=" + i + API_KEY);
                    DadosSerieG dadosTemporada = conv.obterDados(json, DadosSerieG.class);
                    lista.add(dadosTemporada);
                }


                List<Episodio> episodios = lista.stream()
                        .flatMap(t -> t.episodios().stream()
                                .map(d -> new Episodio(t.numero(), d))
                        ).collect(Collectors.toList());

                episodios.stream()
                        .forEach(e -> System.out.println("" +
                                " T"+ e.getTemporada()+
                                " E"+e.getNumeroEpisodio()+
                                " "+e.getTitulo()+
                                " | Nota: "+e.getAvaliacao()));
            }
    }
    private void DadosPesquisados(){

            series = repository.findAll();

            series.stream()
                    .sorted(Comparator.comparing(Serie::getGenero))/// ////////////////////////////////////
                    .forEach(System.out::println);

        }
    private void DadosAtor(){
        System.out.printf("Qual o nome para a busca?\n");
        var nomeAtor = scanner.nextLine();
        System.out.println("Minimo avaliada:\n");
        var avaliacaoPesquisada = scanner.nextDouble() ;
        List<Serie> seriesEncotradas = repository.findByAtoresContainingIgnoreCaseAndAvaliacaoGreaterThanEqual(nomeAtor, avaliacaoPesquisada);
        seriesEncotradas.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()));

    }
    private void DadosTopCinco(){
        List<Serie> seriesTop = repository.findTop5ByOrderByAvaliacaoDesc();
        seriesTop.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()));

    }
    private void DadosPorCategoria(){
        System.out.println("Qual categoria?\n");
        var nomeCategoria = scanner.nextLine();
        Categoria categoria = Categoria.fromPortugues(nomeCategoria);

        List<Serie> serieCategoria = repository.findByGenero(categoria);
        serieCategoria.forEach(System.out::println);
    }
    private void Desafio(){

        System.out.println("Maximo de temporadas: ");
        var maxTemp = scanner.nextInt();
        System.out.println("Avaliação minima: ");
        var minAvalia = scanner.nextDouble();
//        List<Serie> seriesEncotradas = repository.findByTotalTempLessThanEqualAndAvaliacaoGreaterThanEqual(maxTemp, minAvalia);
        List<Serie> seriesEncotradas = repository.seriesPorTemporadaEAvaliacao(maxTemp, minAvalia);
        seriesEncotradas.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao() + " Temporadas " + s.getTotalTemp()));
    }
    private void DadosTrecho(){
        System.out.println("Qual o nome para busca?\n");
        var trecho = scanner.nextLine();
        List<Episodio> episodiosTrecho = repository.episodioPorTrecho(trecho);
        episodiosTrecho.forEach(System.out::println);
        episodiosTrecho.forEach(e ->
                    System.out.printf("Série: %s Temporada %s - Episódio %s - %s\n",
                            e.getSerie().getTitulo(), e.getTemporada(),
                            e.getNumeroEpisodio(), e.getTitulo()));

    }
    private void DadosTopEps(){
        DadosSerie();
        if(seriebt.isPresent()){
            Serie serie = seriebt.get();
        List<Episodio> epsTop = repository.procuraTopEps(serie);
            System.out.printf("1233333333333333333");
        epsTop.forEach(e ->
                    System.out.printf("Série: %s Temporada %s Episódio %s %s Avaliação %s\n",
                            e.getSerie().getTitulo(), e.getTemporada(),
                            e.getNumeroEpisodio(), e.getTitulo(), e.getAvaliacao()));

    }else{
            System.out.println("//////////////////////////////////////////////////////");
        };
    }
    private void DadosDataLanc(){
        DadosSerie();
        if(seriebt.isPresent()){
            System.out.printf("PRESENT\n");
            Serie serie = seriebt.get();
            System.out.println("Digite o ano limite de lançamento\n");
            var anoLanc = scanner.nextInt();
//            scanner.nextLine();
            List<Episodio> episodioPordata = repository.episodiosPorAno(serie, anoLanc);
            episodioPordata.forEach(System.out::println);


        }
    }


    private void DadosLancamentos() {
//        List<Serie> seriesTop = repository.obterLancamentos();
        List<Serie> seriesTop = repository.findTop10ByOrderByLancamentoDesc();
        seriesTop.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao()));
    }
}