package com.example.ms_signos_vitales.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AlertaMedicaDTO {
    private Long idPaciente;
    private String tipoAlerta;
    private String mensaje;
    private LocalDateTime fechaHora;
    private Integer ritmoCardiaco;
    private String presionArterial;
}