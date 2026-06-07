package com.example.ms_signos_vitales.controller;

import com.example.ms_signos_vitales.model.SignoVital;
import com.example.ms_signos_vitales.service.SignoVitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class SignoVitalController {

    private final SignoVitalService service;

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

    @PostMapping
    public ResponseEntity<SignoVital> registrar(@RequestBody SignoVital signo) {
        SignoVital nuevoRegistro = service.registrar(signo);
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