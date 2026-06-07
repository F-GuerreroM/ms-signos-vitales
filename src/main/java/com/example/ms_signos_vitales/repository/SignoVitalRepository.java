package com.example.ms_signos_vitales.repository;

import com.example.ms_signos_vitales.model.SignoVital;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SignoVitalRepository extends JpaRepository<SignoVital, Long> {
    List<SignoVital> findByIdPacienteOrderByFechaRegistroDesc(Long idPaciente);
    List<SignoVital> findByEsAlertaTrueOrderByFechaRegistroDesc();
}