package pe.com.alfinbanco.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.Recurso;

public interface RecursoRepository extends JpaRepository<Recurso, Long> {
    List<Recurso> findBySeccionIdOrderByIdAsc(Long seccionId);
}
