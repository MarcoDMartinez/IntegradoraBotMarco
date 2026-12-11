package bot.catalogo.api;

import bot.catalogo.descuento.DescuentoClient;
import bot.catalogo.producto.Producto;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.math.RoundingMode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductoResponse(
        Long id,
        String nombre,
        BigDecimal precio,
        Long categoriaId,
        String categoriaNombre,
        BigDecimal descuentoPorcentaje,
        BigDecimal precioFinal
) {
    public static ProductoResponse desde(Producto producto, DescuentoClient descuentoClient) {
        var cotizacion = descuentoClient.consultar(producto.getPrecio());
        if (cotizacion.isEmpty()) {
            return new ProductoResponse(
                    producto.getId(), producto.getNombre(), producto.getPrecio(),
                    producto.getCategoria().getId(), producto.getCategoria().getNombre(), null, null
            );
        }

        BigDecimal porcentaje = cotizacion.get().porcentaje();
        BigDecimal finalPrice = producto.getPrecio()
                .multiply(BigDecimal.ONE.subtract(porcentaje.movePointLeft(2)))
                .setScale(2, RoundingMode.HALF_UP);
        return new ProductoResponse(
                producto.getId(), producto.getNombre(), producto.getPrecio(),
                producto.getCategoria().getId(), producto.getCategoria().getNombre(),
                porcentaje, finalPrice
        );
    }
}
