package service;

import dao.ProductoRepository;
import domain.Producto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CarritoService {

    @Autowired
    private ProductoRepository productoRepository;

    private final Map<Integer, List<ItemCarrito>> carritos
            = new HashMap<>();

    private List<ItemCarrito> obtenerCarrito(Integer usuarioId) {
        return carritos.computeIfAbsent(
                usuarioId,
                id -> new ArrayList<>()
        );
    }

    public void agregarProducto(Integer usuarioId, Producto producto) {

        Producto productoActual = productoRepository
                .findById(producto.getId())
                .orElse(null);

        if (productoActual == null
                || !productoActual.isActivo()
                || productoActual.getExistencia() <= 0) {
            return;
        }

        List<ItemCarrito> items = obtenerCarrito(usuarioId);

        for (ItemCarrito item : items) {

            if (item.getProducto().getId().equals(productoActual.getId())) {

                if (item.getCantidad()
                        < productoActual.getExistencia()) {

                    item.setCantidad(item.getCantidad() + 1);
                }

                return;
            }
        }

        items.add(new ItemCarrito(productoActual, 1));
    }

    public void eliminarProducto(Integer usuarioId, Integer idProducto) {

        List<ItemCarrito> items = obtenerCarrito(usuarioId);

        items.removeIf(item
                -> item.getProducto().getId().equals(idProducto));
    }

    public void actualizarCantidad(
            Integer usuarioId,
            Integer idProducto,
            int cantidad) {

        List<ItemCarrito> items = obtenerCarrito(usuarioId);

        for (ItemCarrito item : items) {

            if (item.getProducto().getId().equals(idProducto)) {

                if (cantidad <= 0) {
                    eliminarProducto(usuarioId, idProducto);
                    return;
                }

                Producto productoActual = productoRepository
                        .findById(idProducto)
                        .orElse(null);

                if (productoActual == null
                        || !productoActual.isActivo()
                        || productoActual.getExistencia() <= 0) {

                    eliminarProducto(usuarioId, idProducto);
                    return;
                }

                int cantidadPermitida = Math.min(
                        cantidad,
                        productoActual.getExistencia()
                );

                item.setProducto(productoActual);
                item.setCantidad(cantidadPermitida);

                return;
            }
        }
    }

    public List<ItemCarrito> obtenerItems(Integer usuarioId) {
        return obtenerCarrito(usuarioId);
    }

    public BigDecimal calcularTotal(Integer usuarioId) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : obtenerCarrito(usuarioId)) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int calcularCantidadProductos(Integer usuarioId) {

        int cantidad = 0;

        for (ItemCarrito item : obtenerCarrito(usuarioId)) {
            cantidad += item.getCantidad();
        }

        return cantidad;
    }

    public void vaciarCarrito(Integer usuarioId) {
        obtenerCarrito(usuarioId).clear();
    }
}
