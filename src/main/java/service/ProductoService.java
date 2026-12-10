package service;

import dao.ProductoRepository;
import domain.Producto;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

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

    public Producto buscarProducto(Integer id) {
        return productoRepository.findById(id).orElse(null);
    }

    public void guardarProducto(Producto producto) {
        productoRepository.save(producto);
    }

    public void eliminarProducto(Integer id) {
        productoRepository.deleteById(id);
    }
}
