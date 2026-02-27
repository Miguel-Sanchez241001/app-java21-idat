package pe.com.alfinbanco.app.transversal.dto.user;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.com.alfinbanco.app.entity.enums.UserStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFormDto {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Email(message = "Ingrese un correo válido")
    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    // Para edición puede enviarse vacío y mantener la contraseña actual.
    private String password;

    private UserStatus estado;

    @Builder.Default
    @NotEmpty(message = "Debe asignar al menos un rol")
    private Set<Long> roleIds = new HashSet<>();
}
