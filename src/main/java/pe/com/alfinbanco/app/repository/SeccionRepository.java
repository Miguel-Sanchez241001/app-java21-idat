package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Seccion;


/**
 *
 * RESPONSABLES:
 *
 * MIGUEL SANCHEZ
 *      EXPLICACION DE MANTENIMIENTOS DE Seccion
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *        NOMBRE TECNICO: Query Creation from Method Names
 *          findByWebIdOrderByIdAsc
 *
 *          findByWebIdAndNombreIgnoreCase
 *
 *
 * */
public interface SeccionRepository extends JpaRepository<Seccion, Long> {
    List<Seccion> findByWebIdOrderByIdAsc(Long webId);
    Optional<Seccion> findByWebIdAndNombreIgnoreCase(Long webId, String nombre);
}
