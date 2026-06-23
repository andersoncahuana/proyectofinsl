package pe.edu.upeu.proyectoVentas.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Venta {
    private Long id;
    private LocalDateTime fecha;
    private String comprobante;
    private Double total;
    private Long clienteId;
    private Long usuarioId;
}
