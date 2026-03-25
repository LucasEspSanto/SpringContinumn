package esanto.lucas.continumn;

import esanto.lucas.continumn.model.DadosSerie;
import esanto.lucas.continumn.service.ConsumoAPI;
import esanto.lucas.continumn.service.ConverteDados;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ContinumnApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(ContinumnApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("Primeiro projeto Spring sem web");
		var cApi = new ConsumoAPI();
		var json = cApi.obterDados("https://www.omdbapi.com/?t=true+detective&apikey=4b7db9dd");
		ConverteDados conv = new ConverteDados();
		DadosSerie dados = conv.obterDados(json, DadosSerie.class);
		System.out.println(dados);
	}
}
