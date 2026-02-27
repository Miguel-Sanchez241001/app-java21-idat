package pe.com.alfinbanco.app.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.com.alfinbanco.app.transversal.constant.SessionConstants;
import pe.com.alfinbanco.app.transversal.dto.auth.LoginRequestDto;
import pe.com.alfinbanco.app.transversal.dto.session.SessionUserDto;
import pe.com.alfinbanco.app.service.AuthService;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionConstants.SESSION_USER) != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("loginRequest", new LoginRequestDto());
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@Valid @ModelAttribute("loginRequest") LoginRequestDto loginRequest,
                          BindingResult bindingResult,
                          HttpServletRequest request,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }

        Optional<SessionUserDto> userOpt = authService.authenticate(loginRequest);
        if (userOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Credenciales inválidas o usuario inactivo");
            return "auth/login";
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(SessionConstants.SESSION_USER, userOpt.get());
        // Tiempo estándar de sesión (30 minutos de inactividad).
        session.setMaxInactiveInterval(30 * 60);

        log.info("Sesión iniciada para {}", userOpt.get().getCorreo());
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object user = session.getAttribute(SessionConstants.SESSION_USER);
            log.info("Sesión finalizada para {}", user);
            session.invalidate();
        }
        return "redirect:/login";
    }
}
