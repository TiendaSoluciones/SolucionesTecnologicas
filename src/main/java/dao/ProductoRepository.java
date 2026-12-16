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

    // Buscar productos por categoría
    List<Producto> findByCategoriaId(Integer idCategoria);

    // Productos activos de una categoría
    List<Producto> findByCategoriaIdAndActivoTrue(Integer idCategoria);

// Productos inactivos de una categoría
    List<Producto> findByCategoriaIdAndActivoFalse(Integer idCategoria);

// Buscar productos por nombre dentro de una categoría
    List<Producto> findByCategoriaIdAndNombreContainingIgnoreCase(
            Integer idCategoria, String nombre);

// Buscar activos por nombre dentro de una categoría
    List<Producto> findByCategoriaIdAndActivoTrueAndNombreContainingIgnoreCase(
            Integer idCategoria, String nombre);

// Buscar inactivos por nombre dentro de una categoría
    List<Producto> findByCategoriaIdAndActivoFalseAndNombreContainingIgnoreCase(
            Integer idCategoria, String nombre);

    boolean existsByCategoria_Id(Integer categoriaId);
}
