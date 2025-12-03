package com.team4.patientservice.listener;

import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.repository.TestResultRepository;
import com.team4.patientservice.service.TestResultService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Slf4j
@RequiredArgsConstructor
public class TestResultListener {

    private final TestOrderRepository testOrderRepository;
    private final TestResultRepository testResultRepository;
    private final TestResultService testResultService;

    // Class DTO nội bộ để hứng JSON từ RabbitMQ
    @Data
    public static class MachineEvent {
        private String barcode;      // Chính là sampleId
        private String testCode;     // Mã xét nghiệm (VD: GLU)
        private Double resultValue;  // Kết quả (VD: 5.5)
        private String machineName;  // Tên máy (VD: Cobas 8000)
    }

    @RabbitListener(queues = "lab_result_queue") // Tên hàng đợi
    @Transactional
    public void handleMachineResult(MachineEvent event){
        log.info("Nhận kết quả từ máy: {}", event);

        // 1. Tìm đơn hàng qua Barcode
        TestOrder order = testOrderRepository.findBySampleId(event.getBarcode())
                .orElse(null);

        if (order == null) {
            log.error("Không tìm thấy đơn nào có Barcode: {}", event.getBarcode());
            return;
        }

        boolean dataUpdated = false;

        // 2. Duyệt qua các chỉ số để tìm chỉ số khớp mã (Test Code)
        for (TestResult result : order.getTestResults()) {
            // So sánh không phân biệt hoa thường mã xét nghiệm (VD: glu vs GLU)
            if (result.getFlaggingSet().getCode().equalsIgnoreCase(event.getTestCode())) {

                // 3. Cập nhật dữ liệu
                result.setValueNumeric(event.getResultValue());
                result.setUpdatedAt(LocalDateTime.now());
                result.setIsManuallyUpdated(false); // Đánh dấu đây là dữ liệu tự động, không phải người sửa

                // 4. Gọi logic nghiệp vụ: Tính toán Flag (Bình thường/Bất thường)
                // Hàm này đã được public bên Service, đảm bảo logic nhất quán với nhập tay
                testResultService.calculateFlag(result);

                // 5. Lưu kết quả
                testResultRepository.save(result);
                dataUpdated = true;

                log.info("Automation Success: Đã cập nhật chỉ số {} = {}", event.getTestCode(), event.getResultValue());
            }
        }

        // 6. Cập nhật thông tin người chạy (Conductor)
        if (dataUpdated) {
            // SRS quy định máy chạy thì không có User cụ thể.
            // Set null để hệ thống hiểu đây là Automation (khi export báo cáo sẽ hiển thị là System/Machine)
            order.setConductorUserId(null);

            // Cập nhật thời gian sửa đổi của đơn hàng
            order.setUpdatedAt(LocalDateTime.now());

            testOrderRepository.save(order);
        } else {
            log.warn("Automation Warning: Barcode {} tồn tại nhưng không có chỉ định xét nghiệm nào khớp mã {}",
                    event.getBarcode(), event.getTestCode());
        }
    }
}
