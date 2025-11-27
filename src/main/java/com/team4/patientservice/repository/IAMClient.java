package com.team4.patientservice.repository;

import com.team4.patientservice.configuration.FeignConfig;
import com.team4.patientservice.dto.user.request.userRequest;
import com.team4.patientservice.dto.user.request.userRequestForUpdate;
import com.team4.patientservice.dto.user.response.userResponse;
import com.team4.patientservice.utils.ApiResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@FeignClient(
        name = "iam-service",
        url = "${iam.service.url}",
        configuration = FeignConfig.class
)
public interface IAMClient {

    @PostMapping(value = "/api/auth/register", consumes = "application/json", produces = "application/json")
    ResponseEntity<Void> createUser(@RequestBody userRequest request);

    @GetMapping("/api/auth/users/get")
    ResponseEntity<ApiResponse<List<userResponse>>> getAllUsers();

    @GetMapping("/api/auth/users/{id}")
    ResponseEntity<ApiResponse<userResponse>>getUserById(@PathVariable("id") Long id);

    @DeleteMapping("/api/auth/deleteUser/{id}")
    ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable("id") Long id);

    @PutMapping("/api/auth/users/{id}")
    ResponseEntity<ApiResponse<userResponse>>updateUser(
            @PathVariable("id") Long id,
            @RequestBody userRequestForUpdate request
            );

    @GetMapping("api/auth/users/me")
    ResponseEntity<ApiResponse<userResponse>>getUserFromToken();

    @GetMapping("/api/auth/users/by-email")
    ResponseEntity<ApiResponse<userResponse>> getUserByEmail(@RequestParam("email") String email);
}

