
package service;

import dao.DetallePedidoRepository;
import domain.DetallePedido;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DetallePedidoService {

    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    public List<DetallePedido> listarDetallesPorPedido(Integer pedidoId) {
        return detallePedidoRepository.findByPedido_Id(pedidoId);
    }

    public void guardarDetalle(DetallePedido detallePedido) {
        detallePedidoRepository.save(detallePedido);
    }
}
