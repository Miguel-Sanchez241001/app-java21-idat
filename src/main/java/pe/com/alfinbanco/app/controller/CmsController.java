package pe.com.alfinbanco.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.com.alfinbanco.app.transversal.dto.cms.RecursoFormDto;
import pe.com.alfinbanco.app.transversal.dto.cms.SeccionFormDto;
import pe.com.alfinbanco.app.transversal.dto.cms.WebFormDto;
import pe.com.alfinbanco.app.entity.enums.ResourceType;
import pe.com.alfinbanco.app.service.CmsService;
import pe.com.alfinbanco.app.service.PermissionService;

@Slf4j
@Controller
@RequestMapping("/cms")
@RequiredArgsConstructor
public class CmsController {

    private final CmsService cmsService;
    private final PermissionService permissionService;

    @GetMapping("/webs")
    public String webs(Model model, HttpSession session) {
        permissionService.requirePermission(session, "CMS_WEB_VIEW");
        model.addAttribute("webs", cmsService.listWebs());
        model.addAttribute("webForm", new WebFormDto());
        return "cms/webs";
    }

    @PostMapping("/webs")
    public String saveWeb(@Valid @ModelAttribute("webForm") WebFormDto webForm,
                          BindingResult bindingResult,
                          HttpSession session,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        permissionService.requirePermission(session, "CMS_WEB_EDIT");
        if (bindingResult.hasErrors()) {
            model.addAttribute("webs", cmsService.listWebs());
            return "cms/webs";
        }
        try {
            cmsService.saveWeb(webForm);
            redirectAttributes.addFlashAttribute("successMessage", "Web guardada correctamente");
            return "redirect:/cms/webs";
        } catch (IllegalArgumentException ex) {
            log.warn("No se pudo guardar la web: {}", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("webs", cmsService.listWebs());
            return "cms/webs";
        }
    }

    @GetMapping("/webs/{webId}/secciones")
    public String sections(@PathVariable Long webId, Model model, HttpSession session) {
        permissionService.requirePermission(session, "CMS_WEB_VIEW");
        model.addAttribute("web", cmsService.findWebById(webId));
        model.addAttribute("sections", cmsService.listSectionsByWeb(webId));
        model.addAttribute("sectionForm", SeccionFormDto.builder().webId(webId).build());
        return "cms/sections";
    }

    @PostMapping("/secciones")
    public String createSection(@Valid @ModelAttribute("sectionForm") SeccionFormDto sectionForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        permissionService.requirePermission(session, "CMS_SECTION_EDIT");
        if (bindingResult.hasErrors()) {
            model.addAttribute("web", cmsService.findWebById(sectionForm.getWebId()));
            model.addAttribute("sections", cmsService.listSectionsByWeb(sectionForm.getWebId()));
            return "cms/sections";
        }
        try {
            cmsService.createSection(sectionForm);
            redirectAttributes.addFlashAttribute("successMessage", "Sección creada");
            return "redirect:/cms/webs/" + sectionForm.getWebId() + "/secciones";
        } catch (IllegalArgumentException ex) {
            log.warn("No se pudo crear la sección: {}", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("web", cmsService.findWebById(sectionForm.getWebId()));
            model.addAttribute("sections", cmsService.listSectionsByWeb(sectionForm.getWebId()));
            return "cms/sections";
        }
    }

    @GetMapping("/secciones/{sectionId}/recursos")
    public String resources(@PathVariable Long sectionId, Model model, HttpSession session) {
        permissionService.requirePermission(session, "CMS_WEB_VIEW");
        model.addAttribute("section", cmsService.findSectionById(sectionId));
        model.addAttribute("resources", cmsService.listResourcesBySection(sectionId));
        model.addAttribute("resourceForm", RecursoFormDto.builder().seccionId(sectionId).build());
        return "cms/resources";
    }

    @PostMapping("/recursos")
    public String createResource(@Valid @ModelAttribute("resourceForm") RecursoFormDto resourceForm,
                                 BindingResult bindingResult,
                                 HttpSession session,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        permissionService.requirePermission(session, "CMS_RESOURCE_EDIT");
        if (bindingResult.hasErrors()) {
            model.addAttribute("section", cmsService.findSectionById(resourceForm.getSeccionId()));
            model.addAttribute("resources", cmsService.listResourcesBySection(resourceForm.getSeccionId()));
            return "cms/resources";
        }

        try {
            cmsService.createResource(resourceForm);
            redirectAttributes.addFlashAttribute("successMessage", "Recurso creado");
            return "redirect:/cms/secciones/" + resourceForm.getSeccionId() + "/recursos";
        } catch (IllegalArgumentException ex) {
            log.warn("No se pudo crear el recurso: {}", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("section", cmsService.findSectionById(resourceForm.getSeccionId()));
            model.addAttribute("resources", cmsService.listResourcesBySection(resourceForm.getSeccionId()));
            return "cms/resources";
        }
    }

    @ModelAttribute("resourceTypes")
    public ResourceType[] resourceTypes() {
        return ResourceType.values();
    }
}
