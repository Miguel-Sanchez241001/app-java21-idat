package pe.com.alfinbanco.app.transversal.dto.cms;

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
public class WebDto {
    private Long id;
    private String alias;
    private String descripcion;
}
