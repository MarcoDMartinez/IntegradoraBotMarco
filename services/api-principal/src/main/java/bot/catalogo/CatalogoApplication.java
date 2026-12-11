package bot.catalogo;

import bot.catalogo.categoria.Categoria;
import bot.catalogo.categoria.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CatalogoApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatalogoApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCategories(CategoriaRepository categorias) {
        return args -> {
            if (categorias.count() == 0) {
                categorias.saveAll(List.of(
                        new Categoria("General"),
                        new Categoria("Bebidas"),
                        new Categoria("Electronica")
                ));
            }
        };
    }
}
