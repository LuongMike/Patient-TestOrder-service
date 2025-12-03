package com.team4.patientservice.service;

import com.team4.patientservice.dto.result.ResultInputDTO;
import com.team4.patientservice.dto.result.TestResultDTO;
import com.team4.patientservice.model.DataType;
import com.team4.patientservice.model.OrderStatus;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.repository.TestResultRepository;
import com.team4.patientservice.utils.getUserByIAM;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TestResultService {

    private final TestResultRepository testResultRepository;
    private final TestOrderRepository testOrderRepository;
    private final AuditLogService auditLogService;
    private final getUserByIAM getUserByIAM;

    private static final String KEYWORD_POSITIVE = "positive";
    private static final String KEYWORD_DETECTED = "detected";
    private static final String KEYWORD_DUONG_TINH = "duong tinh";

    @Transactional
    public TestResultDTO updateResult(Long resultId, ResultInputDTO input){
        //1, Fetch TestResult
        TestResult result = testResultRepository.findById(resultId)
                .orElseThrow(() -> new EntityNotFoundException("Not found result by id: " + resultId));
        //2,  Update values based on input
        if (result.getFlaggingSet().getDataType() == DataType.NUMERIC) {
            result.setValueNumeric(input.getValueNumeric());
            result.setValueString(null);
        } else {
            result.setValueString(input.getValueString());
            result.setValueNumeric(null);
        }

        // 3. Flagging Logic - Compare with snapshotted minRefValue/maxRefValue
        calculateFlag(result);

        // 4. Update Audit info
        result.setIsManuallyUpdated(input.getIsManuallyUpdated());
        result.setIsAbnormal(input.getIsAbnormal());
        result.setUpdatedAt(LocalDateTime.now());
        result.setBatch(input.getBatch());
        result.setLotNumber(input.getLotNumber());

        // Update conductor if available
        Long conductorId = getUserByIAM.getUserByToken().getId();
        if (conductorId != null) {
            result.getTestOrder().setConductorUserId(conductorId);
        }
        // 5. Update TestOrder status/timestamp if needed
        TestOrder order = result.getTestOrder();
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setUpdatedAt(LocalDateTime.now());
        }

        // 6. Save and return DTO
        result = testResultRepository.save(result);
        testOrderRepository.save(order);

        return mapToDTO(result);
    }

    public List<TestResultDTO> getResultsByOrderId(Long orderId) {
        List<TestResult> results = testResultRepository.findByTestOrder_TestOrderId(orderId);
        return results.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    public void calculateFlag(TestResult result) {
        // String logic
        if (result.getValueNumeric() == null && result.getValueString() != null) {
            String val = result.getValueString().toLowerCase();
            if (val.contains(KEYWORD_POSITIVE) || val.contains(KEYWORD_DETECTED) || val.contains(KEYWORD_DUONG_TINH)) {
                result.setIsAbnormal(true);
                result.setFlagCode("P");
            } else {
                result.setIsAbnormal(false);
                result.setFlagCode("N");
            }
            return;
        }

        // Numeric logic
        if (result.getValueNumeric() != null && result.getMinRefValue() != null && result.getMaxRefValue() != null) {
            double val = result.getValueNumeric();
            if (val < result.getMinRefValue()) {
                result.setIsAbnormal(true);
                result.setFlagCode("L");
            } else if (val > result.getMaxRefValue()) {
                result.setIsAbnormal(true);
                result.setFlagCode("H");
            } else {
                // No range or value
                result.setFlagCode("N");
                result.setIsAbnormal(false);
            }
        }
    }

    private TestResultDTO mapToDTO(TestResult result) {
        String testCode = (result.getFlaggingSet() != null) ? result.getFlaggingSet().getCode() : "";
        String testName = (result.getFlaggingSet() != null) ? result.getFlaggingSet().getName() : "Unknown Parameter";
        String testingMachine = (result.getFlaggingSet() != null) ? result.getFlaggingSet().getTesting_machine() : "";

        return TestResultDTO.builder()
                .id(result.getId())
                .testCode(testCode)
                .testName(testName)
                .valueNumeric(result.getValueNumeric())
                .valueString(result.getValueString())
                .unit(result.getUnit())
                .refRangeDisplay(result.getRefRangeDisplay())
                .flagCode(result.getFlagCode())
                .isAbnormal(result.getIsAbnormal())
                .testingMachine(testingMachine)
                .build();
    }
}
