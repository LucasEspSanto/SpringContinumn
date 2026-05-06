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
            Optional<Serie> serie = series.stream()
                    .filter(s -> s.getTitulo().toLowerCase().contains(tituloPesquisado.toLowerCase()))// erro
                    .findFirst();
            if(serie.isPresent()){ //-----------
                System.out.println("DS-P");

                var serieE = serie.get();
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

            Optional<Serie> serie = repository.findByTituloContainingIgnoreCase(tituloPesquisado);
        if(serie.isPresent()){ //-----------

                var serieE = serie.get();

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
        //O desafio será fazer uma derived query onde podemos fazer uma busca pelas séries que tenham até um número
        // máximo de temporadas e com uma avaliação maior ou igual a um determinado valor.
        System.out.println("Maximo de temporadas: ");
        var maxTemp = scanner.nextInt();
        System.out.println("Avaliação minima: ");
        var minAvalia = scanner.nextDouble();
        List<Serie> seriesEncotradas = repository.findByTotalTempLessThanEqualAndAvaliacaoGreaterThanEqual(maxTemp, minAvalia);
        seriesEncotradas.forEach(s -> System.out.println(s.getTitulo() + " Avaliação: " + s.getAvaliacao() + " Temporadas " + s.getTotalTemp()));
    }




    }//