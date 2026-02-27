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
public class WebFormDto {
    private Long id;

    @NotBlank(message = "El alias es obligatorio")
    private String alias;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;
}
