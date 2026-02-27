package pe.com.alfinbanco.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.com.alfinbanco.app.transversal.dto.cms.RecursoDto;
import pe.com.alfinbanco.app.transversal.dto.cms.RecursoFormDto;
import pe.com.alfinbanco.app.transversal.dto.cms.SeccionDto;
import pe.com.alfinbanco.app.transversal.dto.cms.SeccionFormDto;
import pe.com.alfinbanco.app.transversal.dto.cms.WebDto;
import pe.com.alfinbanco.app.transversal.dto.cms.WebFormDto;
import pe.com.alfinbanco.app.entity.Recurso;
import pe.com.alfinbanco.app.entity.Seccion;
import pe.com.alfinbanco.app.entity.WebSite;
import pe.com.alfinbanco.app.transversal.mapper.CmsMapper;
import pe.com.alfinbanco.app.repository.RecursoRepository;
import pe.com.alfinbanco.app.repository.SeccionRepository;
import pe.com.alfinbanco.app.repository.WebSiteRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class CmsService {

    private final WebSiteRepository webSiteRepository;
    private final SeccionRepository seccionRepository;
    private final RecursoRepository recursoRepository;

    @Transactional(readOnly = true)
    public List<WebDto> listWebs() {
        return webSiteRepository.findAllByOrderByAliasAsc().stream()
                .map(CmsMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public WebDto findWebById(Long webId) {
        WebSite webSite = webSiteRepository.findById(webId)
                .orElseThrow(() -> new IllegalArgumentException("Web no encontrada"));
        return CmsMapper.toDto(webSite);
    }

    @Transactional
    public void saveWeb(WebFormDto webFormDto) {
        if (webFormDto.getId() == null) {
            createWeb(webFormDto);
            return;
        }
        updateWeb(webFormDto);
    }

    @Transactional(readOnly = true)
    public List<SeccionDto> listSectionsByWeb(Long webId) {
        return seccionRepository.findByWebIdOrderByIdAsc(webId).stream()
                .map(CmsMapper::toDto)
                .toList();
    }

    @Transactional
    public void createSection(SeccionFormDto sectionForm) {
        WebSite webSite = webSiteRepository.findById(sectionForm.getWebId())
                .orElseThrow(() -> new IllegalArgumentException("Web no encontrada"));

        Seccion seccion = Seccion.builder()
                .web(webSite)
                .nombre(sectionForm.getNombre().trim())
                .build();

        seccionRepository.save(seccion);
        log.info("Sección '{}' creada para web {}", seccion.getNombre(), webSite.getAlias());
    }

    @Transactional(readOnly = true)
    public List<RecursoDto> listResourcesBySection(Long seccionId) {
        return recursoRepository.findBySeccionIdOrderByIdAsc(seccionId).stream()
                .map(CmsMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeccionDto findSectionById(Long sectionId) {
        Seccion section = seccionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Sección no encontrada"));
        return CmsMapper.toDto(section);
    }

    @Transactional
    public void createResource(RecursoFormDto resourceFormDto) {
        Seccion seccion = seccionRepository.findById(resourceFormDto.getSeccionId())
                .orElseThrow(() -> new IllegalArgumentException("Sección no encontrada"));

        Recurso recurso = Recurso.builder()
                .seccion(seccion)
                .tipo(resourceFormDto.getTipo())
                .titulo(resourceFormDto.getTitulo().trim())
                .contenido(resourceFormDto.getContenido().trim())
                .build();

        recursoRepository.save(recurso);
        log.info("Recurso '{}' agregado en sección {}", recurso.getTitulo(), seccion.getNombre());
    }

    @Transactional(readOnly = true)
    public List<RecursoDto> findResourcesByWebAliasAndSection(String alias, String seccionNombre) {
        WebSite webSite = webSiteRepository.findByAliasIgnoreCase(alias)
                .orElseThrow(() -> new IllegalArgumentException("Web no encontrada con alias: " + alias));

        Seccion seccion = seccionRepository.findByWebIdAndNombreIgnoreCase(webSite.getId(), seccionNombre)
                .orElseThrow(() -> new IllegalArgumentException("Sección no encontrada: " + seccionNombre));

        return recursoRepository.findBySeccionIdOrderByIdAsc(seccion.getId()).stream()
                .map(CmsMapper::toDto)
                .toList();
    }

    private void createWeb(WebFormDto webFormDto) {
        WebSite webSite = WebSite.builder()
                .alias(webFormDto.getAlias().trim())
                .descripcion(webFormDto.getDescripcion().trim())
                .build();
        webSiteRepository.save(webSite);
        log.info("Web creada con alias {}", webSite.getAlias());
    }

    private void updateWeb(WebFormDto webFormDto) {
        WebSite webSite = webSiteRepository.findById(webFormDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Web no encontrada"));
        webSite.setAlias(webFormDto.getAlias().trim());
        webSite.setDescripcion(webFormDto.getDescripcion().trim());
        webSiteRepository.save(webSite);
        log.info("Web actualizada con id {}", webSite.getId());
    }
}
