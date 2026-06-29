package com.example.ms_signos_vitales.controller;

import com.example.ms_signos_vitales.dto.AlertaMedicaDTO; // <-- Asegúrate de importar el DTO que creamos
import com.example.ms_signos_vitales.model.SignoVital;
import com.example.ms_signos_vitales.service.SignoVitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate; // <-- Import de RabbitMQ
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime; // <-- Import para la fecha
import java.util.List;

@RestController
@RequestMapping("/api/signos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class SignoVitalController {

    private final SignoVitalService service;
    
    // 1. Añadimos RabbitTemplate. Al ser 'final', Lombok lo inyecta automáticamente.
    private final RabbitTemplate rabbitTemplate; 

    @GetMapping
    public List<SignoVital> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/paciente/{idPaciente}")
    public List<SignoVital> historialPaciente(@PathVariable Long idPaciente) {
        return service.historialPorPaciente(idPaciente);
    }

    @GetMapping("/alertas")
    public List<SignoVital> obtenerAlertas() {
        return service.listarAlertasCriticas();
    }

    // 2. Modificamos SOLO el POST para que actúe como Productor de RabbitMQ
    @PostMapping
    public ResponseEntity<SignoVital> registrar(@RequestBody SignoVital signo) {
        
        // Guardamos el registro en BD de forma normal
        SignoVital nuevoRegistro = service.registrar(signo);
        
        // ==============================================================
        // PRODUCTOR 1: Evaluación de anomalías y envío a RabbitMQ
        // ==============================================================
        if (nuevoRegistro.getRitmoCardiaco() > 100 || nuevoRegistro.getRitmoCardiaco() < 60) {
            
            System.out.println("⚠️ Anomalía detectada en paciente " + nuevoRegistro.getIdPaciente() + ". Disparando alerta...");
            
            AlertaMedicaDTO alerta = new AlertaMedicaDTO();
            alerta.setIdPaciente(nuevoRegistro.getIdPaciente());
            alerta.setTipoAlerta("Ritmo Cardíaco Crítico");
            alerta.setMensaje("El paciente presenta un ritmo de " + nuevoRegistro.getRitmoCardiaco() + " bpm.");
            alerta.setFechaHora(LocalDateTime.now());
            alerta.setRitmoCardiaco(nuevoRegistro.getRitmoCardiaco());
            alerta.setPresionArterial(nuevoRegistro.getPresionArterial());

            // Disparamos la alerta al Exchange
            rabbitTemplate.convertAndSend("hospital.exchange", "alerta.critica", alerta);
        }
        // ==============================================================

        return new ResponseEntity<>(nuevoRegistro, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<SignoVital> actualizar(@PathVariable Long id, @RequestBody SignoVital signo) {
        SignoVital signoActualizado = service.actualizar(id, signo);
        if (signoActualizado != null) {
            return ResponseEntity.ok(signoActualizado);
        }
        return ResponseEntity.notFound().build();
    }
}