package com.team4.patientservice.clients;

import com.team4.patientservice.dto.DocDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "iam-service", url = "http://localhost:8083")
public interface iamclient {
    @GetMapping("/api/doc/{id}")
    DocDTO getDocById(@PathVariable("id") Long id);
}
