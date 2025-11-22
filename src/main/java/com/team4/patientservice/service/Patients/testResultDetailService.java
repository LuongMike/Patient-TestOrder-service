package com.team4.patientservice.service.Patients;

import com.team4.patientservice.dto.patients.request.UpdateDetailRequest;
import com.team4.patientservice.dto.patients.response.TestResultDetailDTO;
import com.team4.patientservice.dto.user.response.userResponse;
import com.team4.patientservice.model.FlaggingSet;
import com.team4.patientservice.model.TestOrderEntity.TestOrder;
import com.team4.patientservice.model.TestOrderEntity.TestResult;
import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import com.team4.patientservice.model.enumEntity.DataType;
import com.team4.patientservice.repository.TestOrder.testOrderRepository;
import com.team4.patientservice.repository.TestOrder.testResultDetailRepository;
import com.team4.patientservice.repository.TestOrder.testResultRepository;
import com.team4.patientservice.utils.getUserByIAM;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class testResultDetailService {

    private final testResultDetailRepository testResultDetailRepository;
    private final testResultRepository testResultRepository;
    private final testOrderRepository testOrderRepository;
    private final AuditLogService auditLogService;
    private final getUserByIAM getUserByIAM;

    @Transactional
    public TestResultDetail updateDetail(Long detailId, UpdateDetailRequest req) {

        TestResultDetail detail = testResultDetailRepository.findById(detailId)
                .orElseThrow(() -> new NoSuchElementException("Detail not found"));

        FlaggingSet flag = detail.getFlaggingSet();

        if (flag.getDataType() == DataType.NUMERIC) {
            detail.setValueNumeric(req.getValueNumeric());
            detail.setValueString(null);
        } else {
            detail.setValueString(req.getValueString());
            detail.setValueNumeric(null);
        }

        calculateAbnormal(detail);

        userResponse creatorUserId = getUserByIAM.getUserByToken();

        detail.setIsManuallyUpdated(true);
        detail.setUpdatedAt(LocalDateTime.now());
        detail.setBatch(req.getBatch());
        detail.setLotNumber(req.getLot());

        testResultDetailRepository.save(detail);

        TestResult testResult = detail.getTestResult();
        testResult.setUpdatedAt(LocalDateTime.now());
        testResultRepository.save(testResult);

        TestOrder testOrder = testResult.getTestOrder();
        testOrder.setConductorUserId(creatorUserId.getId());
        testOrder.setUpdatedAt(LocalDateTime.now());

        testOrderRepository.save(testOrder);

        auditLogService.createAudiLog(creatorUserId.getId(), "UPDATE TEST ORDER RESULT",
                LocalDateTime.now(), "Update test order result for patient", detail.getId());

        return detail;
    }

    private void calculateAbnormal(TestResultDetail d) {
        if (d.getValueNumeric() == null && d.getValueString() != null) {
            String val = d.getValueString().toLowerCase();

            if (val.contains("positive") || val.contains("detected")) {
                d.setIsAbnormal(true);
                d.setFlagCode("P");
            } else {
                d.setIsAbnormal(false);
                d.setFlagCode("N");
            }
            return;
        }

        if (d.getValueNumeric() == null) {
            d.setIsAbnormal(false);
            d.setFlagCode(null);
            return;
        }

        Double value = d.getValueNumeric();
        Double low = d.getMinRefValue();
        Double high = d.getMaxRefValue();

        if (low == null || high == null) {
            d.setIsAbnormal(false);
            d.setFlagCode(null);
            return;
        }

        if (value < low) {
            d.setIsAbnormal(true);
            d.setFlagCode("L");
        } else if (value > high) {
            d.setIsAbnormal(true);
            d.setFlagCode("H");
        } else {
            d.setIsAbnormal(false);
            d.setFlagCode("N");
        }
    }

    public TestResultDetailDTO mapToDTO(TestResultDetail detail) {
        return TestResultDetailDTO.builder()
                .id(detail.getId())
                .testCode(detail.getFlaggingSet() != null ? detail.getFlaggingSet().getCode() : null)
                .testName(detail.getFlaggingSet() != null ? detail.getFlaggingSet().getName() : null)
                .valueNumeric(detail.getValueNumeric())
                .valueString(detail.getValueString())
                .batch(detail.getBatch())
                .lot(detail.getLotNumber())
                .unit(detail.getUnit())
                .refRangeDisplay(detail.getRefRangeDisplay())
                .isAbnormal(detail.getIsAbnormal())
                .flagCode(detail.getFlagCode())
                .isManuallyUpdated(detail.getIsManuallyUpdated())
                .testingMachine(detail.getFlaggingSet().getTesting_machine())
                .build();
    }

    public List<TestResultDetailDTO> getAllTestResultDetailByIdTestOrder(Long testOrderId){
        TestOrder testOrder = testOrderRepository.findById(testOrderId).orElseThrow(() -> new NoSuchElementException("Can't not find test result by this id"));
        TestResult mainResult = testOrder.getTestResults().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Data integrity error: Order has no result container"));
        List<TestResultDetail> details = mainResult.getDetails();
        List<TestResultDetailDTO> dtoList = new ArrayList<>();
        for (TestResultDetail d : details) {
            dtoList.add(mapToDTO(d));
        }
        return dtoList;
    }
}
