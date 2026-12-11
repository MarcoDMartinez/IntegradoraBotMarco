package bot.catalogo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogoApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void getProductosEsPublicoYNoFallaSiDescuentosNoResponde() throws Exception {
        mockMvc.perform(get("/productos"))
                .andExpect(status().isOk());
    }

    @Test
    void postSinCredencialesDevuelve401() throws Exception {
        mockMvc.perform(post("/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postConCredencialesIncorrectasDevuelve401() throws Exception {
        mockMvc.perform(post("/productos")
                        .with(httpBasic("incorrecto", "incorrecto"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void postValidoPersisteYDevuelve201AunqueFalleElAuxiliar() throws Exception {
        mockMvc.perform(post("/productos")
                        .with(httpBasic("catalog-admin", "test-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Producto de prueba"))
                .andExpect(jsonPath("$.precioFinal").doesNotExist());
    }

    @Test
    void postConDatosFaltantesDevuelve400() throws Exception {
        mockMvc.perform(post("/productos")
                        .with(httpBasic("catalog-admin", "test-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarProductoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/productos/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void categoriaInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/categorias/999999/productos"))
                .andExpect(status().isNotFound());
    }

    private String productJson() {
        return """
                {"nombre":"Producto de prueba","precio":100.00,"categoriaId":1}
                """;
    }
}
