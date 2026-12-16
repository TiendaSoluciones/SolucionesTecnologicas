package dao;

import domain.DetallePedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    List<DetallePedido> findByPedido_Id(Integer pedidoId);
    boolean existsByProducto_Id(Integer productoId);
}
