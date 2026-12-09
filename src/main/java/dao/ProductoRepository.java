package dao;

import domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    //Buscar por nombre
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    //Listar productos activos 
    List<Producto> findByActivoTrue();

    //Listar productos inactivos
    List<Producto> findByActivoFalse();

    //Buscar productos activos por nombre
    List<Producto> findByActivoTrueAndNombreContainingIgnoreCase(String nombre);

    //Buscar productos inactivos por nombre
    List<Producto> findByActivoFalseAndNombreContainingIgnoreCase(String nombre);
}
