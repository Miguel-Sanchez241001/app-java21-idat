package pe.com.alfinbanco.app.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.com.alfinbanco.app.transversal.dto.cms.RecursoDto;
import pe.com.alfinbanco.app.service.CmsService;

@RestController
@RequestMapping("/api/cms")
@RequiredArgsConstructor
public class CmsApiController {

    private final CmsService cmsService;

    @GetMapping("/webs/{alias}/secciones/{seccion}/recursos")
    public ResponseEntity<?> getResources(@PathVariable String alias,
                                          @PathVariable String seccion) {
        try {
            List<RecursoDto> recursos = cmsService.findResourcesByWebAliasAndSection(alias, seccion);
            return ResponseEntity.ok(Map.of(
                    "web", alias,
                    "seccion", seccion,
                    "total", recursos.size(),
                    "recursos", recursos
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", ex.getMessage()
            ));
        }
    }
}
