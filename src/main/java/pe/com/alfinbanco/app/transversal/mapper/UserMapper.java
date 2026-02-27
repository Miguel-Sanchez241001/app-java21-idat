package pe.com.alfinbanco.app.transversal.mapper;

import java.util.Set;
import java.util.stream.Collectors;

import lombok.experimental.UtilityClass;
import pe.com.alfinbanco.app.transversal.dto.session.SessionUserDto;
import pe.com.alfinbanco.app.transversal.dto.user.RoleOptionDto;
import pe.com.alfinbanco.app.transversal.dto.user.UserDto;
import pe.com.alfinbanco.app.transversal.dto.user.UserFormDto;
import pe.com.alfinbanco.app.entity.Rol;
import pe.com.alfinbanco.app.entity.Usuario;

@UtilityClass
public class UserMapper {

    public static UserDto toDto(Usuario usuario) {
        return UserDto.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .correo(usuario.getCorreo())
                .estado(usuario.getEstado())
                .roles(usuario.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet()))
                .build();
    }

    public static UserFormDto toFormDto(Usuario usuario) {
        return UserFormDto.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .correo(usuario.getCorreo())
                .estado(usuario.getEstado())
                .roleIds(usuario.getRoles().stream().map(Rol::getId).collect(Collectors.toSet()))
                .build();
    }

    public static RoleOptionDto toRoleOptionDto(Rol rol) {
        return RoleOptionDto.builder()
                .id(rol.getId())
                .nombre(rol.getNombre())
                .build();
    }

    public static SessionUserDto toSessionDto(Usuario usuario) {
        Set<String> roles = usuario.getRoles().stream()
                .map(Rol::getNombre)
                .collect(Collectors.toSet());

        Set<String> permisos = usuario.getRoles().stream()
                .flatMap(rol -> rol.getPermisos().stream())
                .map(permiso -> permiso.getCodigo())
                .collect(Collectors.toSet());

        return SessionUserDto.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .correo(usuario.getCorreo())
                .roles(roles)
                .permisos(permisos)
                .build();
    }
}
