package pe.com.alfinbanco.app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import pe.com.alfinbanco.app.service.PermissionService;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final PermissionService permissionService;

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("user", permissionService.currentSessionUser(session));
        return "dashboard";
    }
}
