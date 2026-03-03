package pe.com.alfinbanco.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.com.alfinbanco.app.entity.WebSite;

/**
 *
 * RESPONSABLES:
 *
 * MARTIN GIRON:
 *      EXPLICACION DE MANTENIMIENTOS DE WebSite
 *          ANOTACIONES
 *          C: CREATE
 *          R: READ
 *          U: UPDATE
 *          D: DELETE
 *
 *       NOMBRE TECNICO: Query Creation from Method Names
 *       findAllByOrderByAliasAsc
 *       findByAliasIgnoreCase
 *
 * */
public interface WebSiteRepository extends JpaRepository<WebSite, Long> {
    List<WebSite> findAllByOrderByAliasAsc();
    Optional<WebSite> findByAliasIgnoreCase(String alias);
}
