package com.hms.appointment.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.hms.appointment.dto.DoctorDTO;
import com.hms.appointment.dto.PatientDTO;

import reactor.core.publisher.Mono;

@Service
public class ApiService {
    @Autowired
    private WebClient.Builder webClient;

// ApiService.java
public Mono<Boolean> doctorExists(Long id) {
    return webClient.build()
            .get()
            .uri("http://localhost:9092/profile/doctor/exists/" + id) // <-- FIXED
            .retrieve()
            .bodyToMono(Boolean.class)
            .onErrorReturn(false);
}

public Mono<Boolean> patientExists(Long id) {
    return webClient.build()
            .get()
            .uri("http://localhost:9092/profile/patient/exists/" + id) // <-- FIXED
            .retrieve()
            .bodyToMono(Boolean.class)
            .onErrorReturn(false);
}

    public Mono<PatientDTO> getPatientById(String id) {
        return webClient.build()
                .get()
                .uri("http://localhost:9092/profile/patient/get/" + id)
                .retrieve()
                .bodyToMono(PatientDTO.class);
    }

    public Mono<DoctorDTO> getDoctorById(String id) {
        return webClient.build()
                .get()
                .uri("http://localhost:9092/profile/doctor/get/" + id)
                .retrieve()
                .bodyToMono(DoctorDTO.class);
    }
}
