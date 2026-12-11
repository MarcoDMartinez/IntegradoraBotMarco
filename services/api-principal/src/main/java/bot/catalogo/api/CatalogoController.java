package bot.catalogo.api;

import bot.catalogo.categoria.Categoria;
import bot.catalogo.categoria.CategoriaRepository;
import bot.catalogo.descuento.DescuentoClient;
import bot.catalogo.producto.Producto;
import bot.catalogo.producto.ProductoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class CatalogoController {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final DescuentoClient descuentoClient;

    public CatalogoController(
            ProductoRepository productos,
            CategoriaRepository categorias,
            DescuentoClient descuentoClient
    ) {
        this.productos = productos;
        this.categorias = categorias;
        this.descuentoClient = descuentoClient;
    }

    @GetMapping("/productos")
    public List<ProductoResponse> listarProductos() {
        return productos.findAll().stream()
                .map(producto -> ProductoResponse.desde(producto, descuentoClient))
                .toList();
    }

    @GetMapping("/productos/{id}")
    public ProductoResponse buscarProducto(@PathVariable Long id) {
        Producto producto = productos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        return ProductoResponse.desde(producto, descuentoClient);
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crearProducto(@Valid @RequestBody CrearProductoRequest request) {
        Categoria categoria = categorias.findById(request.categoriaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada"));
        Producto producto = productos.save(new Producto(request.nombre().trim(), request.precio(), categoria));
        return ProductoResponse.desde(producto, descuentoClient);
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> listarCategorias() {
        return categorias.findAll().stream()
                .map(categoria -> new CategoriaResponse(
                        categoria.getId(),
                        categoria.getNombre(),
                        productos.findByCategoriaId(categoria.getId()).stream()
                                .map(producto -> ProductoResponse.desde(producto, descuentoClient))
                                .toList()
                ))
                .toList();
    }

    @GetMapping("/categorias/{id}/productos")
    public List<ProductoResponse> listarProductosDeCategoria(@PathVariable Long id) {
        if (!categorias.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria no encontrada");
        }
        return productos.findByCategoriaId(id).stream()
                .map(producto -> ProductoResponse.desde(producto, descuentoClient))
                .toList();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(@Valid @RequestBody CrearCategoriaRequest request) {
        Categoria categoria = categorias.save(new Categoria(request.nombre().trim()));
        return new CategoriaResponse(categoria.getId(), categoria.getNombre(), List.of());
    }
}
