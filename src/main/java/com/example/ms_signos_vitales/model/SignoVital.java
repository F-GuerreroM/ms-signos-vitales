package com.example.ms_signos_vitales.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "SIGNOS_VITALES")
public class SignoVital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_signo")
    private Long idSigno;

    @Column(name = "id_paciente", nullable = false)
    private Long idPaciente;

    @Column(name = "ritmo_cardiaco")
    private Integer ritmoCardiaco;

    @Column(name = "presion_arterial", length = 10)
    private String presionArterial;

    private Double temperatura;

    @Column(name = "saturacion_oxigeno")
    private Integer saturacionOxigeno;

    @Column(name = "es_alerta")
    private Boolean esAlerta = false;

    @Column(name = "mensaje_alerta")
    private String mensajeAlerta;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
    }
}