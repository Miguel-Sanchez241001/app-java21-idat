package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Rol;



/**
 *
 * RESPONSABLES:
 *
 * JOHN REYES:
 *      EXPLICACION DE MANTENIMIENTOS DE ROL
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *        NOMBRE TECNICO: Query Creation from Method Names
 *       findAllByOrderByNombreAsc
 *
 *       findByIdIn
 *
 * */
public interface RolRepository extends JpaRepository<Rol, Long> {
    List<Rol> findAllByOrderByNombreAsc();

    Set<Rol> findByIdIn(Set<Long> ids);
}
