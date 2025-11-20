package com.team4.patientservice.clients;

import com.team4.patientservice.dto.DocDTO;
import com.team4.patientservice.dto.UserDTO;
import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
import org.apache.catalina.User;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "iam-service", url = "http://localhost:8083/api/auth")
public interface IamClient {

    @PostMapping("/register")
    UserResponse createUser(@RequestBody UserRequest request);
    @PostMapping
    User AOT();
}
