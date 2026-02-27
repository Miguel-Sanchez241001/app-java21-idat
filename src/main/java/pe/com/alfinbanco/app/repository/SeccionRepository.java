package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Seccion;

public interface SeccionRepository extends JpaRepository<Seccion, Long> {
    List<Seccion> findByWebIdOrderByIdAsc(Long webId);
    Optional<Seccion> findByWebIdAndNombreIgnoreCase(Long webId, String nombre);
}
