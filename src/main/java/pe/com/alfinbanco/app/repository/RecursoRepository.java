package pe.com.alfinbanco.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Recurso;


/**
 *
 * RESPONSABLES:
 *
 * MARTIN GIRON:
 *      EXPLICACION DE MANTENIMIENTOS DE ROL
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *       NOMBRE TECNICO: Query Creation from Method Names
 *       findBySeccionIdOrderByIdAsc
 *
 *
 * */
public interface RecursoRepository extends JpaRepository<Recurso, Long> {
    List<Recurso> findBySeccionIdOrderByIdAsc(Long seccionId);
}
