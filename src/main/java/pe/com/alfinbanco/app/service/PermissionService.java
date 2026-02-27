package pe.com.alfinbanco.app.service;

import java.util.Collections;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;
import pe.com.alfinbanco.app.transversal.constant.SessionConstants;
import pe.com.alfinbanco.app.transversal.dto.session.SessionUserDto;

@Service
public class PermissionService {

    public boolean hasPermission(HttpSession session, String permissionCode) {
        SessionUserDto user = currentSessionUser(session);
        if (user == null) {
            return false;
        }
        Set<String> permisos = user.getPermisos() == null ? Collections.emptySet() : user.getPermisos();
        return permisos.contains(permissionCode);
    }

    public void requirePermission(HttpSession session, String permissionCode) {
        if (!hasPermission(session, permissionCode)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No cuenta con permisos para esta acción");
        }
    }

    public SessionUserDto currentSessionUser(HttpSession session) {
        Object userAttribute = session.getAttribute(SessionConstants.SESSION_USER);
        if (userAttribute instanceof SessionUserDto sessionUserDto) {
            return sessionUserDto;
        }
        return null;
    }
}
