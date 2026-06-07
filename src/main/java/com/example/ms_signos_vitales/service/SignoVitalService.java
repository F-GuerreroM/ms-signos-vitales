package com.example.ms_signos_vitales.service;

import com.example.ms_signos_vitales.model.SignoVital;
import com.example.ms_signos_vitales.repository.SignoVitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SignoVitalService {

    private final SignoVitalRepository repository;

    public List<SignoVital> listarTodos() {
        return repository.findAll();
    }

    public List<SignoVital> historialPorPaciente(Long idPaciente) {
        return repository.findByIdPacienteOrderByFechaRegistroDesc(idPaciente);
    }

    public List<SignoVital> listarAlertasCriticas() {
        return repository.findByEsAlertaTrueOrderByFechaRegistroDesc();
    }

    public Optional<SignoVital> obtenerPorId(Long id) {
        return repository.findById(id);
    }

    public SignoVital registrar(SignoVital signo) {
        // Lógica de negocio: Evaluar si el paciente está en estado crítico
        boolean alerta = false;
        StringBuilder msj = new StringBuilder();

        if (signo.getSaturacionOxigeno() != null && signo.getSaturacionOxigeno() < 90) {
            alerta = true;
            msj.append("Hipoxia (SpO2 baja). ");
        }
        if (signo.getRitmoCardiaco() != null && (signo.getRitmoCardiaco() > 120 || signo.getRitmoCardiaco() < 50)) {
            alerta = true;
            msj.append("Ritmo cardíaco anormal. ");
        }
        
        signo.setEsAlerta(alerta);
        signo.setMensajeAlerta(alerta ? msj.toString() : "Estable");

        return repository.save(signo);
    }
    
    public SignoVital actualizar(Long id, SignoVital signoRecibido) {
    return repository.findById(id).map(signoExistente -> {
        signoExistente.setIdPaciente(signoRecibido.getIdPaciente());
        signoExistente.setRitmoCardiaco(signoRecibido.getRitmoCardiaco());
        signoExistente.setPresionArterial(signoRecibido.getPresionArterial());
        signoExistente.setTemperatura(signoRecibido.getTemperatura());
        signoExistente.setSaturacionOxigeno(signoRecibido.getSaturacionOxigeno());
        
        return repository.save(signoExistente);
    }).orElse(null);
}

    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}