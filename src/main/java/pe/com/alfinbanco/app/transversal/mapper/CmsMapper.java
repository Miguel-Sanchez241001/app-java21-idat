package pe.com.alfinbanco.app.transversal.mapper;

import lombok.experimental.UtilityClass;
import pe.com.alfinbanco.app.transversal.dto.cms.RecursoDto;
import pe.com.alfinbanco.app.transversal.dto.cms.SeccionDto;
import pe.com.alfinbanco.app.transversal.dto.cms.WebDto;
import pe.com.alfinbanco.app.entity.Recurso;
import pe.com.alfinbanco.app.entity.Seccion;
import pe.com.alfinbanco.app.entity.WebSite;

@UtilityClass
public class CmsMapper {

    public static WebDto toDto(WebSite webSite) {
        return WebDto.builder()
                .id(webSite.getId())
                .alias(webSite.getAlias())
                .descripcion(webSite.getDescripcion())
                .build();
    }

    public static SeccionDto toDto(Seccion seccion) {
        return SeccionDto.builder()
                .id(seccion.getId())
                .webId(seccion.getWeb().getId())
                .nombre(seccion.getNombre())
                .build();
    }

    public static RecursoDto toDto(Recurso recurso) {
        return RecursoDto.builder()
                .id(recurso.getId())
                .seccionId(recurso.getSeccion().getId())
                .tipo(recurso.getTipo())
                .titulo(recurso.getTitulo())
                .contenido(recurso.getContenido())
                .build();
    }
}
