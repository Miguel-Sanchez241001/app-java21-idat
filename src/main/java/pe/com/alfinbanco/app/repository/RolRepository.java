package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {
    List<Rol> findAllByOrderByNombreAsc();

    Set<Rol> findByIdIn(Set<Long> ids);
}
