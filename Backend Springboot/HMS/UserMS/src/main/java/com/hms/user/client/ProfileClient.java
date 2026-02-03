package com.hms.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.hms.user.dto.UserDTO;

@FeignClient(name = "profileMS")
public interface ProfileClient {

    @GetMapping("/profile/doctor/add")
    Long addDoctor(@RequestBody UserDTO userDTO);

    @GetMapping("/profile/patient/add")
    Long addPatient(@RequestBody UserDTO userDTO);
}
