package esanto.lucas.continumn;

import esanto.lucas.continumn.repository.SerieRepository;
import esanto.lucas.continumn.service.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ContinumnApplication implements CommandLineRunner {

	@Autowired
	private SerieRepository repository;

	public static void main(String[] args) {
		SpringApplication.run(ContinumnApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {

		Principal menu = new Principal(repository);
		menu.Menu();
	}


}
