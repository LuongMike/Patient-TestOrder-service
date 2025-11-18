package com.team4.patientservice.configuration;

import com.team4.patientservice.token.TokenContextHolder;
import feign.RequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class FeignConfig {

    @Bean
    public RequestInterceptor iamRequestInterceptor() {
        return requestTemplate -> {

            // 1️⃣ Lấy token từ ThreadLocal (set bởi Web Interceptor)
            String token = TokenContextHolder.getToken();
            System.out.println(token);
            // 2️⃣ Kiểm tra token có tồn tại không
            if (token == null || token.isBlank()) {
                log.warn("IAMFeignConfig: No Authorization token found in TokenContextHolder. "
                        + "IAM request will be sent WITHOUT authentication.");
                return;
            }

            // 3️⃣ Đảm bảo token có dạng "Bearer <token>"
            String normalizedToken = normalizeToken(token);

            // 4️⃣ Gắn vào header Authorization
            requestTemplate.header("Authorization", normalizedToken);

            log.debug("IAMFeignConfig: Attached Authorization header → {}", normalizedToken);
        };
    }

    /**
     * Chuẩn hóa token:
     * - Nếu token đã có prefix "Bearer ", giữ nguyên
     * - Nếu token chỉ là JWT thô → tự thêm "Bearer "
     */
    private String normalizeToken(String token) {
        System.out.println("token bắt tại feign config này:" +token);
        if (token.toLowerCase().startsWith("bearer ")) {
            return token;
        }
        return "Bearer " + token;
    }

}
