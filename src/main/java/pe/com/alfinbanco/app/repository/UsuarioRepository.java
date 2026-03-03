package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Usuario;




/**
 *
 * RESPONSABLES:
 *
 * GRECIA MARTINEZ
 *      EXPLICACION DE MANTENIMIENTOS DE USUARIOS
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *        NOMBRE TECNICO: Query Creation from Method Names
 *          existsByCorreo
 *
 *          findAllByOrderByNombreAsc
 *
 * JOHN REYES:
 *      EXPLICACION DE MANTENIMIENTOS DE USUARIOS
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *        NOMBRE TECNICO: Query Creation from Method Names
 *       findByCorreo
 *
 *       existsByCorreoAndIdNot
 *
 *
 *
 *
 * */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = {"roles", "roles.permisos"})
    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);

    boolean existsByCorreo(String correo);

    @EntityGraph(attributePaths = {"roles", "roles.permisos"})
    List<Usuario> findAllByOrderByNombreAsc();
}
