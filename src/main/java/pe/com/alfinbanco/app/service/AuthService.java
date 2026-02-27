package pe.com.alfinbanco.app.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pe.com.alfinbanco.app.dto.auth.LoginRequestDto;
import pe.com.alfinbanco.app.dto.session.SessionUserDto;
import pe.com.alfinbanco.app.entity.Usuario;
import pe.com.alfinbanco.app.entity.enums.UserStatus;
import pe.com.alfinbanco.app.mapper.UserMapper;
import pe.com.alfinbanco.app.repository.UsuarioRepository;
import pe.com.alfinbanco.app.security.hash.HashService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final HashService hashService;

    public Optional<SessionUserDto> authenticate(LoginRequestDto request) {
        String correo = request.getCorreo().trim().toLowerCase();
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(correo);

        if (usuarioOpt.isEmpty()) {
            log.warn("Intento de login con correo no registrado: {}", correo);
            return Optional.empty();
        }

        Usuario usuario = usuarioOpt.get();
        if (usuario.getEstado() != UserStatus.ACTIVO) {
            log.warn("Intento de login con usuario no activo: {} (estado={})", correo, usuario.getEstado());
            return Optional.empty();
        }

        if (!hashService.matches(request.getPassword(), usuario.getPasswordHash())) {
            log.warn("Intento de login con contraseña inválida: {}", correo);
            return Optional.empty();
        }

        log.info("Login exitoso para usuario {}", correo);
        return Optional.of(UserMapper.toSessionDto(usuario));
    }
}
