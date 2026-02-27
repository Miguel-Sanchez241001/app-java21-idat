package pe.com.alfinbanco.app.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import pe.com.alfinbanco.app.service.PermissionService;

@ControllerAdvice
@RequiredArgsConstructor
public class ViewModelAdvice {

    private final PermissionService permissionService;

    @ModelAttribute
    public void addCommonAttributes(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            model.addAttribute("sessionUser", permissionService.currentSessionUser(session));
        }
        model.addAttribute("requestPath", request.getRequestURI());
    }
}
