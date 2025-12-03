package com.team4.patientservice.configuration;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 1. Tạo hàng đợi (Queue) tự động nếu chưa có
    // Giúp bạn không phải vào trang quản lý tạo thủ công
    @Bean
    public Queue labResultQueue() {
        // Tên "lab_result_queue" phải khớp với @RabbitListener
        return new Queue("lab_result_queue", true);
    }

    // 2. Cấu hình bộ chuyển đổi JSON (QUAN TRỌNG ĐỂ SỬA LỖI)
    // Giúp tự động convert JSON từ RabbitMQ sang Java Object
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}