package bot.catalogo.descuento;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

@Component
public class DescuentoClient {
    private static final Logger log = LoggerFactory.getLogger(DescuentoClient.class);
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public DescuentoClient(
            @Value("${DISCOUNT_SERVICE_URL:http://localhost:3001}") String baseUrl,
            ObjectMapper objectMapper
    ) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(700))
                .build();
    }

    public Optional<CotizacionDescuento> consultar(BigDecimal precio) {
        try {
            String precioCodificado = URLEncoder.encode(precio.toPlainString(), StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/descuento?precio=" + precioCodificado))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Servicio de descuentos respondio HTTP {}; se omite el descuento", response.statusCode());
                return Optional.empty();
            }

            JsonNode porcentajeNode = objectMapper.readTree(response.body()).get("porcentaje");
            if (porcentajeNode == null || !porcentajeNode.isNumber()) {
                log.warn("Respuesta del servicio de descuentos invalida; se omite el descuento");
                return Optional.empty();
            }

            BigDecimal porcentaje = porcentajeNode.decimalValue();
            if (porcentaje.signum() < 0 || porcentaje.compareTo(BigDecimal.valueOf(100)) > 0) {
                log.warn("Porcentaje de descuento fuera de rango; se omite el descuento");
                return Optional.empty();
            }
            return Optional.of(new CotizacionDescuento(porcentaje));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Consulta de descuentos interrumpida; se omite el descuento");
            return Optional.empty();
        } catch (IOException | RuntimeException e) {
            log.warn("No se pudo consultar el servicio de descuentos; se omite el descuento: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public record CotizacionDescuento(BigDecimal porcentaje) {
    }
}
