package dao;

import domain.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByFechaPedidoDesc();

    List<Pedido> findByCliente_IdOrderByFechaPedidoDesc(Integer clienteId);
}
