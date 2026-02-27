package pe.com.alfinbanco.app.transversal.dto.cms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.com.alfinbanco.app.entity.enums.ResourceType;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecursoDto {
    private Long id;
    private Long seccionId;
    private ResourceType tipo;
    private String titulo;
    private String contenido;
}
