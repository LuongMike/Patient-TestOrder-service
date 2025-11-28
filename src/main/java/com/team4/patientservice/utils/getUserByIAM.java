package com.team4.patientservice.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.dto.request.UserRequest;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.repository.IAMClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class getUserByIAM {

    private final IAMClient iamClient;
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(getUserByIAM.class);

    public UserResponse getUserByToken() {
        ApiResponse<UserResponse> response = iamClient.getUserFromToken().getBody();
        if (response.getData() == null) {
            throw new RuntimeException("Invalid token or user not found");
        }
        return response.getData();
    }

    public UserResponse createUser(UserRequest request) {

        // Biến để lưu trữ thông báo lỗi thân thiện hơn nếu xảy ra lỗi 400
        String userFriendlyMessage = "Đã xảy ra lỗi khi tạo người dùng trong hệ thống IAM.";

        try {

            log.info("Attempting to register user with email: {}", request.getEmail());
            ResponseEntity<Void> response = iamClient.createUser(request);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("User registered successfully in IAM. Status: 201 Created.");

                log.info("Fetching detailed user information using email: {}", request.getEmail());

                ResponseEntity<ApiResponse<UserResponse>> userResponse =
                        iamClient.getUserByEmail(request.getEmail());

                ApiResponse<UserResponse> apiResponse = userResponse.getBody();

                if (apiResponse != null && apiResponse.getData() != null) {
                    return apiResponse.getData();
                } else {
                    log.error("Failed to fetch user data after successful registration. API Response was null or data was empty.");
                    throw new RuntimeException("Tạo người dùng thành công nhưng không thể lấy thông tin chi tiết từ IAM.");
                }
            }

            throw new RuntimeException("Tạo người dùng thất bại với trạng thái không mong muốn: " + response.getStatusCode());

        } catch (feign.FeignException.BadRequest e) {
            String errorBody = e.contentUTF8();
            log.error("Error 400 Bad Request from IAM. Body: {}", errorBody, e);

            try {
                // Cố gắng trích xuất thông báo lỗi chi tiết từ JSON
                ObjectMapper mapper = new ObjectMapper();
                userFriendlyMessage = mapper.readTree(errorBody)
                        .path("message")
                        .asText(userFriendlyMessage);
            } catch (Exception jsonEx) {
                log.warn("Could not parse JSON error body from IAM.", jsonEx);
            }

            throw new RuntimeException(userFriendlyMessage, e);

        } catch (feign.FeignException e) {
            log.error("General Feign Error from IAM. Status: {}, Body: {}", e.status(), e.contentUTF8(), e);
            throw new RuntimeException("Lỗi giao tiếp với dịch vụ IAM (Status: " + e.status() + ")", e);

        } catch (Exception e) {
            log.error("Error while creating/fetching user in IAM.", e);
            throw new RuntimeException("Đã xảy ra lỗi không mong muốn trong quá trình tạo/lấy user IAM", e);
        }
    }

    public UserResponse getUserById(Long id) {
        ApiResponse<UserResponse> response = iamClient.getUserById(id).getBody();
        if (response.getData() == null) {
            throw new RuntimeException("Cannot find user with ID: " + id);
        }
        return response.getData();
    }

    public UserResponse updateUser(Long id, UserRequest request) {
        ApiResponse<UserResponse> response = iamClient.updateUser(id, request).getBody();
        if (response.getData() == null) {
            throw new RuntimeException("Failed to update user");
        }
        return response.getData();
    }
}
