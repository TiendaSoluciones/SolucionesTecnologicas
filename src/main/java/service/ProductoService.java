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
