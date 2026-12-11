package bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        if (mensaje == null || mensaje.trim().isEmpty()) {
            return ayuda();
        }

        String texto = mensaje.trim();
        String comando;
        String argumento = "";

        int espacio = texto.indexOf(' ');
        if (espacio >= 0) {
            comando = texto.substring(0, espacio).trim();
            argumento = texto.substring(espacio + 1).trim();
        } else {
            comando = texto;
        }

        comando = comando.toLowerCase().replace("/", "");

        try {
            switch (comando) {
                case "listar":
                    return listar();
                case "buscar":
                    return buscar(argumento);
                case "categorias":
                    return categorias();
                case "agregar":
                    return agregar(argumento);
                case "inicio":
                case "ayuda":
                case "help":
                    return ayuda();
                default:
                    return "Comando no reconocido.\n\n" + ayuda();
            }
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "No fue posible contactar la API. Verifica que el servicio este en linea.";
        }
    }

    private String ayuda() {
        return "Comandos disponibles:\n"
                + "listar\n"
                + "buscar <id>\n"
                + "categorias\n"
                + "agregar Nombre | precio | categoriaId";
    }

    private String listar() throws Exception {
        String json = api.get("/productos");
        if (json == null) {
            return "No hay productos disponibles.";
        }

        JSONArray productos = new JSONArray(json);
        if (productos.length() == 0) {
            return "No hay productos registrados.";
        }

        StringBuilder salida = new StringBuilder("Productos:\n");
        for (int i = 0; i < productos.length(); i++) {
            salida.append(formatearProducto(productos.getJSONObject(i))).append("\n");
        }
        return salida.toString().trim();
    }

    private String buscar(String argumento) throws Exception {
        if (argumento.isEmpty()) {
            return "Uso: buscar <id>";
        }

        long id;
        try {
            id = Long.parseLong(argumento);
        } catch (NumberFormatException e) {
            return "El id debe ser un numero entero.";
        }

        String json = api.get("/productos/" + id);
        if (json == null) {
            return "No existe un producto con el id " + id + ".";
        }

        return "Producto encontrado:\n" + formatearProducto(new JSONObject(json));
    }

    private String categorias() throws Exception {
        String json = api.get("/categorias");
        if (json == null) {
            return "No hay categorias disponibles.";
        }

        JSONArray categorias = new JSONArray(json);
        if (categorias.length() == 0) {
            return "No hay categorias registradas.";
        }

        StringBuilder salida = new StringBuilder("Categorias:\n");
        for (int i = 0; i < categorias.length(); i++) {
            JSONObject categoria = categorias.getJSONObject(i);
            String nombre = texto(categoria, "nombre", "name");
            salida.append("- ").append(nombre).append(" (id: ")
                    .append(valor(categoria, "id")).append(")\n");

            JSONArray productos = categoria.optJSONArray("productos");
            if (productos == null || productos.length() == 0) {
                salida.append("  Sin productos\n");
            } else {
                for (int j = 0; j < productos.length(); j++) {
                    salida.append("  ").append(formatearProducto(productos.getJSONObject(j))).append("\n");
                }
            }
        }
        return salida.toString().trim();
    }

    private String agregar(String argumento) throws Exception {
        if (argumento.isEmpty()) {
            return "Uso: agregar Nombre | precio | categoriaId";
        }

        String[] partes = argumento.split("\\|");
        if (partes.length != 3) {
            return "Formato incorrecto. Usa: agregar Nombre | precio | categoriaId";
        }

        String nombre = partes[0].trim();
        String precioTexto = partes[1].trim();
        String categoriaTexto = partes[2].trim();

        if (nombre.isEmpty()) {
            return "El nombre del producto es obligatorio.";
        }

        double precio;
        long categoriaId;
        try {
            precio = Double.parseDouble(precioTexto.replace(',', '.'));
            categoriaId = Long.parseLong(categoriaTexto);
        } catch (NumberFormatException e) {
            return "Precio y categoriaId deben ser numeros validos.";
        }
        if (precio < 0) {
            return "El precio no puede ser negativo.";
        }

        JSONObject cuerpo = new JSONObject()
                .put("nombre", nombre)
                .put("precio", precio)
                .put("categoriaId", categoriaId);

        int estado = api.post("/productos", cuerpo.toString());
        switch (estado) {
            case 201:
            case 200:
                return "Producto agregado correctamente.";
            case 400:
                return "La API rechazo los datos. Revisa el nombre, precio y categoria.";
            case 401:
                return "Acceso denegado. Revisa usuario y contrasena en credenciales.txt.";
            case 404:
                return "No existe la categoria indicada.";
            default:
                return "La API respondio con el estado " + estado + " al agregar el producto.";
        }
    }

    private String formatearProducto(JSONObject producto) {
        String nombre = texto(producto, "nombre", "name");
        Object id = producto.opt("id");
        Object precio = precioFinal(producto);

        String categoria = "";
        JSONObject categoriaObjeto = producto.optJSONObject("categoria");
        if (categoriaObjeto != null) {
            categoria = " | Categoria: " + texto(categoriaObjeto, "nombre", "name");
        } else {
            Object categoriaNombre = producto.opt("categoriaNombre");
            if (categoriaNombre != null && categoriaNombre != JSONObject.NULL) {
                categoria = " | Categoria: " + categoriaNombre;
            }
        }

        String resultado = "- " + nombre + " (id: " + id + ") | Precio: $" + precio + categoria;

        Object descuento = producto.opt("descuentoPorcentaje");
        if (descuento == null || descuento == JSONObject.NULL) {
            descuento = producto.opt("descuento");
        }
        if (descuento instanceof Number) {
            resultado += " | Descuento: " + descuento + "%";
        } else if (producto.optJSONObject("descuento") != null) {
            Object porcentaje = producto.optJSONObject("descuento").opt("porcentaje");
            if (porcentaje instanceof Number) {
                resultado += " | Descuento: " + porcentaje + "%";
            }
        }
        return resultado;
    }

    private Object precioFinal(JSONObject producto) {
        Object precio = producto.opt("precioFinal");
        if (precio == JSONObject.NULL) {
            precio = producto.opt("finalPrice");
        }
        if (precio == JSONObject.NULL) {
            precio = producto.opt("precio");
        }
        if (precio == JSONObject.NULL) {
            precio = producto.opt("price");
        }
        return precio == null || precio == JSONObject.NULL ? "N/A" : precio;
    }

    private String texto(JSONObject objeto, String... claves) {
        for (String clave : claves) {
            Object valor = objeto.opt(clave);
            if (valor != null && valor != JSONObject.NULL) {
                return String.valueOf(valor);
            }
        }
        return "Sin nombre";
    }

    private Object valor(JSONObject objeto, String clave) {
        Object valor = objeto.opt(clave);
        return valor == null || valor == JSONObject.NULL ? "N/A" : valor;
    }
}
