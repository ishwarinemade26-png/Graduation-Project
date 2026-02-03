package com.hms.profile.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.entity.Doctor;
import com.hms.profile.exception.HmsException;
import com.hms.profile.repository.DoctorRepository;

@Service
public class DoctorServiceImpl implements DoctorService{


    @Autowired
    private DoctorRepository doctorRepository;
    
        @Override
        public Long addDoctor(DoctorDTO doctorDTO) throws HmsException {
            if(doctorDTO.getEmail()!=null && doctorRepository.findByEmail(doctorDTO.getEmail()).isPresent())throw new HmsException("DOCTOR_ALREADY_EXISTS");
            if(doctorDTO.getLicenseNo()!=null && doctorRepository.findByLicenseNo(doctorDTO.getLicenseNo()).isPresent()) throw new HmsException("DOCTOR_ALREADY_EXISTS");
           return doctorRepository.save(doctorDTO.toEntity()).getId();
        }
    
        @Override
        public DoctorDTO getDoctorById(Long doctorId) throws HmsException {
            return doctorRepository.findById(doctorId).orElseThrow(() -> new HmsException("DOCTOR_NOT_FOUND")).toDTO();
        
    }

        @Override
public DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HmsException {
    Doctor existing = doctorRepository.findById(doctorDTO.getId())
        .orElseThrow(() -> new HmsException("DOCTOR_NOT_FOUND"));

    if (doctorDTO.getDob() != null) existing.setDob(doctorDTO.getDob());
    if (doctorDTO.getPhone() != null) existing.setPhone(doctorDTO.getPhone());
    if (doctorDTO.getAddress() != null) existing.setAddress(doctorDTO.getAddress());
    if (doctorDTO.getLicenseNo() != null) existing.setLicenseNo(doctorDTO.getLicenseNo());
    if (doctorDTO.getSpecialization() != null) existing.setSpecialization(doctorDTO.getSpecialization());
    if (doctorDTO.getDepartment() != null) existing.setDepartment(doctorDTO.getDepartment());
    if (doctorDTO.getTotalExp() != null) existing.setTotalExp(doctorDTO.getTotalExp());

    return doctorRepository.save(existing).toDTO();
}

        @Override
        public Boolean doctorExists(Long id) throws HmsException {
           return doctorRepository.existsById(id);
        }

        @Override
        public List<DoctorDropdown> getDoctorDropdowns() throws HmsException {
            return doctorRepository.findAllDoctorDropdowns();
        }

        @Override
        public List<DoctorDropdown>getDoctorsById(List<Long> ids) throws HmsException{
            return doctorRepository.findAllDoctorDropdownsByIds(ids);
        }
}
