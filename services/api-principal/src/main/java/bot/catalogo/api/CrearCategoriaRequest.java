package bot.catalogo.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearCategoriaRequest(@NotBlank @Size(max = 100) String nombre) {
}
