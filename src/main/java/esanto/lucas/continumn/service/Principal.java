package esanto.lucas.continumn.service;

import esanto.lucas.continumn.model.DadosSerie;
import esanto.lucas.continumn.model.DadosSerieG;
import esanto.lucas.continumn.model.Episodio;
import esanto.lucas.continumn.model.Serie;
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
            System.out.println("Menu:\n 1. Serie \n 2. Episodio\n 3. Listar Series Buscadas\n > Qualquer outra p/ sair");
            int resposta = scanner.nextInt();
            scanner.nextLine();
            if (resposta == 1){
                DadosSerie();

                }else if(resposta == 2) {
                DadosEpisodio();

            }else if(resposta == 3){
                DadosPesquisados();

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

            Optional<Serie> serie = series.stream()
                    .filter(s -> s.getTitulo().toLowerCase().contains(tituloPesquisado.toLowerCase()))
                    .findFirst();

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





    }//