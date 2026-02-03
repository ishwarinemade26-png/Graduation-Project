package com.hms.appointment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.entity.Prescription;

public interface PrescriptionRepository extends CrudRepository<Prescription, Long>{
    Optional<Prescription> findByAppointment_Id(Long id);  // for one
    List<Prescription> findAllByAppointment_Id(Long id);   
      List<Prescription> findAllByPatientId(Long patientId);
       List<PrescriptionDetails> getPrescriptionsByPatientId(Long patientId);
}
