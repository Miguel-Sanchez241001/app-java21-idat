package pe.com.alfinbanco.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Permiso;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
}
