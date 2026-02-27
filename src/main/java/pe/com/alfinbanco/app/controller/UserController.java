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
import pe.com.alfinbanco.app.transversal.dto.user.UserFormDto;
import pe.com.alfinbanco.app.entity.enums.UserStatus;
import pe.com.alfinbanco.app.service.PermissionService;
import pe.com.alfinbanco.app.service.UserService;

@Slf4j
@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PermissionService permissionService;

    @GetMapping
    public String list(Model model, HttpSession session) {
        permissionService.requirePermission(session, "USER_VIEW");
        model.addAttribute("users", userService.listUsers());
        return "users/list";
    }

    @GetMapping("/nuevo")
    public String newUser(Model model, HttpSession session) {
        permissionService.requirePermission(session, "USER_CREATE");
        model.addAttribute("userForm", userService.buildCreateForm());
        model.addAttribute("isEdit", false);
        model.addAttribute("roles", userService.listAvailableRoles());
        return "users/form";
    }

    @GetMapping("/{id}/editar")
    public String editUser(@PathVariable Long id, Model model, HttpSession session) {
        permissionService.requirePermission(session, "USER_EDIT");
        model.addAttribute("userForm", userService.findFormById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("roles", userService.listAvailableRoles());
        return "users/form";
    }

    @PostMapping("/guardar")
    public String saveUser(@Valid @ModelAttribute("userForm") UserFormDto userForm,
                           BindingResult bindingResult,
                           HttpSession session,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (userForm.getId() == null) {
            permissionService.requirePermission(session, "USER_CREATE");
        } else {
            permissionService.requirePermission(session, "USER_EDIT");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", userForm.getId() != null);
            model.addAttribute("roles", userService.listAvailableRoles());
            return "users/form";
        }

        try {
            userService.save(userForm);
            redirectAttributes.addFlashAttribute("successMessage", "Usuario guardado correctamente");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException ex) {
            log.warn("No se pudo guardar el usuario: {}", ex.getMessage());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("isEdit", userForm.getId() != null);
            model.addAttribute("roles", userService.listAvailableRoles());
            return "users/form";
        }
    }

    @PostMapping("/{id}/deshabilitar")
    public String disableUser(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        permissionService.requirePermission(session, "USER_DISABLE");
        userService.disableUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "Usuario deshabilitado");
        return "redirect:/usuarios";
    }

    @ModelAttribute("userStatuses")
    public UserStatus[] userStatuses() {
        return UserStatus.values();
    }
}
