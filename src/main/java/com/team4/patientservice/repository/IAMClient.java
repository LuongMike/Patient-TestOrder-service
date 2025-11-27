package com.team4.patientservice.repository;

import com.team4.patientservice.configuration.FeignConfig;
import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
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
    ResponseEntity<Void> createUser(@RequestBody UserRequest request);

    @GetMapping("/api/auth/users/get")
    ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers();

    @GetMapping("/api/auth/users/{id}")
    ResponseEntity<ApiResponse<UserResponse>>getUserById(@PathVariable("id") Long id);

    @DeleteMapping("/api/auth/deleteUser/{id}")
    ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable("id") Long id);

    @PutMapping("/api/auth/users/{id}")
    ResponseEntity<ApiResponse<UserResponse>>updateUser(
            @PathVariable("id") Long id,
            @RequestBody UserRequest request
            );

    @GetMapping("api/auth/users/me")
    ResponseEntity<ApiResponse<UserResponse>>getUserFromToken();

    @GetMapping("/api/auth/users/by-email")
    ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(@RequestParam("email") String email);
}

