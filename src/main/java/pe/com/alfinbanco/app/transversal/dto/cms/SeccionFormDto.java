package pe.com.alfinbanco.app.transversal.dto.cms;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeccionFormDto {
    private Long webId;

    @NotBlank(message = "El nombre de la sección es obligatorio")
    private String nombre;
}
