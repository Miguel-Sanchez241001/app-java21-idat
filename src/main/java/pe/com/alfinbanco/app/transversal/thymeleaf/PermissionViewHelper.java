package pe.com.alfinbanco.app.transversal.thymeleaf;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import pe.com.alfinbanco.app.service.PermissionService;

@Component("permissionHelper")
@RequiredArgsConstructor
public class PermissionViewHelper {

    private final PermissionService permissionService;

    public boolean has(String permissionCode) {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return false;
        }
        HttpSession session = attrs.getRequest().getSession(false);
        if (session == null) {
            return false;
        }
        return permissionService.hasPermission(session, permissionCode);
    }
}
