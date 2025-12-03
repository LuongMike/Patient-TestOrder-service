package com.team4.patientservice.service;


import com.team4.patientservice.dto.TestOrderExcelDTO;
import com.team4.patientservice.model.OrderStatus;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.utils.ExcelGenerator;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestOrderExportService {

    private final TestOrderRepository testOrderRepository;

    public Resource exportTestOrders(List<Long> ids, String fileName) {

        List<TestOrder> orders = resolveTestOrders(ids);

        List<TestOrderExcelDTO> rows = orders.stream()
                .map(this::toExcelDTO)
                .toList();

        byte[] excelBytes = ExcelGenerator.generate(rows);

        return new ByteArrayResource(excelBytes);
    }

    private List<TestOrder> resolveTestOrders(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            LocalDate start = LocalDate.now().withDayOfMonth(1);
            LocalDate end = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
            return testOrderRepository.findByCreatedAtBetween(start.atStartOfDay(), end.atTime(23, 59, 59));
        }
        return testOrderRepository.findByTestOrderIdInAndIsActiveTrue(ids);
    }

    private TestOrderExcelDTO toExcelDTO(TestOrder order) {

        boolean isCompleted = order.getStatus() == OrderStatus.COMPLETED;

        // Xử lý hiển thị người chạy / máy chạy
        // Lưu ý: Bạn cần sửa TestOrderExcelDTO đổi type field runBy từ Long -> String mới chứa được chữ "Machine"
        String runByDisplay = "";
        if (isCompleted) {
            if (order.getConductorUserId() != null) {
                runByDisplay = String.valueOf(order.getConductorUserId()); // Người chạy
            } else {
                // Máy chạy (Automation) -> Lấy tên máy từ kết quả đầu tiên
                if (order.getTestResults() != null && !order.getTestResults().isEmpty()) {
                    runByDisplay = "Machine: " + order.getTestResults().get(0).getFlaggingSet().getTesting_machine();
                } else {
                    runByDisplay = "System/Auto";
                }
            }
        }

        return new TestOrderExcelDTO(
                order.getTestOrderId(),
                order.getPatient().getFullName(),
                order.getPatient().getGender().toString(),
                order.getPatient().getDateOfBirth(),
                order.getPatient().getPhoneNumber(),
                order.getStatus(),
                order.getCreatorUserId(),
                order.getCreatedAt(),
                runByDisplay,
                isCompleted ? order.getUpdatedAt() : null
        );
    }

    public String generateDefaultFileName() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm"));
        return "Test_Orders-" + date;
    }

    public String validateAndFormatName(String name) {
        if (!name.matches("[a-zA-Z0-9\\-_ ]+")) {
            throw new IllegalArgumentException("Filename contains invalid characters!");
        }
        return name;
    }
}
