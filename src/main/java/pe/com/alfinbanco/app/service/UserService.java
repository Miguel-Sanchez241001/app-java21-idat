package pe.com.alfinbanco.app.service;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.com.alfinbanco.app.transversal.dto.user.RoleOptionDto;
import pe.com.alfinbanco.app.transversal.dto.user.UserDto;
import pe.com.alfinbanco.app.transversal.dto.user.UserFormDto;
import pe.com.alfinbanco.app.entity.Rol;
import pe.com.alfinbanco.app.entity.Usuario;
import pe.com.alfinbanco.app.entity.enums.UserStatus;
import pe.com.alfinbanco.app.transversal.mapper.UserMapper;
import pe.com.alfinbanco.app.repository.RolRepository;
import pe.com.alfinbanco.app.repository.UsuarioRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final HashService hashService;

    @Transactional(readOnly = true)
    public List<UserDto> listUsers() {
        return usuarioRepository.findAllByOrderByNombreAsc().stream()
                .map(user -> UserMapper.toDto(user))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleOptionDto> listAvailableRoles() {
        return rolRepository.findAllByOrderByNombreAsc().stream()
                .map(user -> UserMapper.toRoleOptionDto(user))
                .toList();
    }

    @Transactional(readOnly = true)
    public UserFormDto buildCreateForm() {
        return UserFormDto.builder()
                .estado(UserStatus.ACTIVO)
                .build();
    }

    @Transactional(readOnly = true)
    public UserFormDto findFormById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return UserMapper.toFormDto(usuario);
    }

    @Transactional
    public void save(UserFormDto formDto) {
        if (formDto.getId() == null) {
            createUser(formDto);
            return;
        }
        updateUser(formDto);
    }

    @Transactional
    public void disableUser(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setEstado(UserStatus.INACTIVO);
        usuarioRepository.save(usuario);
        log.info("Usuario {} deshabilitado", usuario.getCorreo());
    }

    private void createUser(UserFormDto formDto) {
        validateUniqueEmailForCreate(formDto.getCorreo());
        String plainPassword = Objects.requireNonNullElse(formDto.getPassword(), "");
        if (plainPassword.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria para crear un usuario");
        }

        Set<Rol> roles = resolveRoles(formDto.getRoleIds());
        Usuario usuario = Usuario.builder()
                .nombre(formDto.getNombre().trim())
                .correo(formDto.getCorreo().trim().toLowerCase())
                .passwordHash(hashService.hash(plainPassword))
                .estado(formDto.getEstado() == null ? UserStatus.ACTIVO : formDto.getEstado())
                .roles(roles)
                .build();

        usuarioRepository.save(usuario);
        log.info("Usuario creado: {} con {} rol(es)", usuario.getCorreo(), roles.size());
    }

    private void updateUser(UserFormDto formDto) {
        Usuario usuario = usuarioRepository.findById(formDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        validateUniqueEmailForUpdate(formDto.getCorreo(), usuario.getId());

        usuario.setNombre(formDto.getNombre().trim());
        usuario.setCorreo(formDto.getCorreo().trim().toLowerCase());
        usuario.setEstado(formDto.getEstado() == null ? UserStatus.ACTIVO : formDto.getEstado());
        usuario.setRoles(resolveRoles(formDto.getRoleIds()));

        String plainPassword = Objects.requireNonNullElse(formDto.getPassword(), "");
        if (!plainPassword.isBlank()) {
            usuario.setPasswordHash(hashService.hash(plainPassword));
            log.info("Se actualizó contraseña para usuario {}", usuario.getCorreo());
        }

        usuarioRepository.save(usuario);
        log.info("Usuario actualizado: {}", usuario.getCorreo());
    }

    private Set<Rol> resolveRoles(Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new IllegalArgumentException("Debe asignar al menos un rol");
        }
        Set<Rol> roles = rolRepository.findByIdIn(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new IllegalArgumentException("Se detectaron roles inválidos en la selección");
        }
        return roles;
    }

    private void validateUniqueEmailForCreate(String correo) {
        if (usuarioRepository.existsByCorreo(correo.trim().toLowerCase())) {
            throw new IllegalArgumentException("El correo ya existe en el sistema");
        }
    }

    private void validateUniqueEmailForUpdate(String correo, Long userId) {
        if (usuarioRepository.existsByCorreoAndIdNot(correo.trim().toLowerCase(), userId)) {
            throw new IllegalArgumentException("El correo ya existe en el sistema");
        }
    }
}
