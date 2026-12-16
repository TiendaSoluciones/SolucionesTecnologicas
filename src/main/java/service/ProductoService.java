package service;

import dao.ProductoRepository;
import dao.DetallePedidoRepository;
import domain.Producto;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    // Listar productos de una categoría específica
    public List<Producto> listarProductosPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoriaId(idCategoria);
    }

    // Productos activos de una categoría
    public List<Producto> listarActivosPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoriaIdAndActivoTrue(idCategoria);
    }

// Productos inactivos de una categoría
    public List<Producto> listarInactivosPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoriaIdAndActivoFalse(idCategoria);
    }

// Buscar productos por nombre dentro de una categoría
    public List<Producto> buscarPorNombreYCategoria(Integer idCategoria, String nombre) {
        return productoRepository.findByCategoriaIdAndNombreContainingIgnoreCase(idCategoria, nombre);
    }

// Buscar activos por nombre dentro de una categoría
    public List<Producto> buscarActivosPorNombreYCategoria(Integer idCategoria, String nombre) {
        return productoRepository.findByCategoriaIdAndActivoTrueAndNombreContainingIgnoreCase(idCategoria, nombre);
    }

// Buscar inactivos por nombre dentro de una categoría
    public List<Producto> buscarInactivosPorNombreYCategoria(Integer idCategoria, String nombre) {
        return productoRepository.findByCategoriaIdAndActivoFalseAndNombreContainingIgnoreCase(idCategoria, nombre);
    }

    // Listar solamente activos
    public List<Producto> listarProductosActivos() {
        return productoRepository.findByActivoTrue();
    }

    // Listar solamente inactivos
    public List<Producto> listarProductosInactivos() {
        return productoRepository.findByActivoFalse();
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Buscar activos por nombre
    public List<Producto> buscarActivosPorNombre(String nombre) {
        return productoRepository.findByActivoTrueAndNombreContainingIgnoreCase(nombre);
    }

    // Buscar inactivos por nombre
    public List<Producto> buscarInactivosPorNombre(String nombre) {
        return productoRepository.findByActivoFalseAndNombreContainingIgnoreCase(nombre);
    }

    /**
     * Filtro combinado del catálogo.
     *
     * @param busqueda texto a buscar en nombre o descripción (opcional)
     * @param estado todos | activos | inactivos
     * @param categoriaId id de categoría (opcional)
     * @param precioMin precio mínimo (opcional)
     * @param precioMax precio máximo (opcional)
     * @param disponibilidad todos | disponibles | agotados
     * @param orden recientes | precio_asc | precio_desc | nombre_asc |
     * nombre_desc | existencia_desc
     */
    public List<Producto> filtrarProductos(
            String busqueda,
            String estado,
            Integer categoriaId,
            BigDecimal precioMin,
            BigDecimal precioMax,
            String disponibilidad,
            String orden) {

        String texto = (busqueda == null) ? "" : busqueda.trim().toLowerCase();

        java.util.stream.Stream<Producto> stream = productoRepository.findAll().stream();

        // Estado
        if ("activos".equals(estado)) {
            stream = stream.filter(Producto::isActivo);
        } else if ("inactivos".equals(estado)) {
            stream = stream.filter(p -> !p.isActivo());
        }

        // Categoría
        if (categoriaId != null) {
            stream = stream.filter(p -> p.getCategoria() != null
                    && categoriaId.equals(p.getCategoria().getId()));
        }

        // Búsqueda por nombre o descripción
        if (!texto.isEmpty()) {
            stream = stream.filter(p
                    -> (p.getNombre() != null && p.getNombre().toLowerCase().contains(texto))
                    || (p.getDescripcion() != null && p.getDescripcion().toLowerCase().contains(texto)));
        }

// Rango de precio
        if (precioMin != null) {
            stream = stream.filter(
                    p -> p.getPrecio().compareTo(precioMin) >= 0
            );
        }

        if (precioMax != null) {
            stream = stream.filter(
                    p -> p.getPrecio().compareTo(precioMax) <= 0
            );
        }

        // Disponibilidad
        if ("disponibles".equals(disponibilidad)) {
            stream = stream.filter(p -> p.getExistencia() > 0);
        } else if ("agotados".equals(disponibilidad)) {
            stream = stream.filter(p -> p.getExistencia() <= 0);
        }

        // Ordenamiento
        java.util.Comparator<Producto> comparador;
        String criterio = (orden == null) ? "recientes" : orden;

        switch (criterio) {
            case "precio_asc":
                comparador = java.util.Comparator.comparing(Producto::getPrecio);
                break;
            case "precio_desc":
                comparador = java.util.Comparator.comparing(Producto::getPrecio).reversed();
                break;
            case "nombre_asc":
                comparador = java.util.Comparator.comparing(
                        p -> p.getNombre() == null ? "" : p.getNombre().toLowerCase());
                break;
            case "nombre_desc":
                comparador = java.util.Comparator.<Producto, String>comparing(
                        p -> p.getNombre() == null ? "" : p.getNombre().toLowerCase()).reversed();
                break;
            case "existencia_desc":
                comparador = java.util.Comparator.comparingInt(Producto::getExistencia).reversed();
                break;
            default:
                comparador = java.util.Comparator.comparing(
                        Producto::getId,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()));
                break;
        }

        return stream.sorted(comparador).collect(java.util.stream.Collectors.toList());
    }

    public Producto buscarProducto(Integer id) {
        return productoRepository.findById(id).orElse(null);
    }

    public void guardarProducto(Producto producto) {
        productoRepository.save(producto);
    }

    public void eliminarProducto(Integer id) {
        productoRepository.deleteById(id);
    }

    public boolean tienePedidos(Integer id) {
        return detallePedidoRepository.existsByProducto_Id(id);
    }

    public boolean tieneProductosEnCategoria(Integer categoriaId) {
        return productoRepository.existsByCategoria_Id(categoriaId);
    }
}
