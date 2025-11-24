package com.team4.patientservice.service.Patients;

import com.team4.patientservice.dto.patients.request.TestOrderRequest;
import com.team4.patientservice.dto.patients.request.updateTestOrderRequest;
import com.team4.patientservice.dto.patients.response.TestResultDetailDTO;
import com.team4.patientservice.dto.patients.response.FlaggingResponse;
import com.team4.patientservice.dto.patients.response.testOrderResponse;
import com.team4.patientservice.dto.user.response.userResponse;
import com.team4.patientservice.model.FlaggingSet;
import com.team4.patientservice.model.TestOrderEntity.TestOrder;
import com.team4.patientservice.model.TestOrderEntity.TestResult;
import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.enumEntity.OrderStatus;
import com.team4.patientservice.repository.TestOrder.testOrderRepository;
import com.team4.patientservice.repository.TestOrder.testResultDetailRepository;
import com.team4.patientservice.repository.TestOrder.testResultRepository;
import com.team4.patientservice.repository.flaggingSetRepository;
import com.team4.patientservice.repository.PatientRepository;
import com.team4.patientservice.utils.getUserByIAM;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class testOrderService {

    private final testOrderRepository testOrderRepository;
    private final PatientRepository patientsRepository;
    private final getUserByIAM getUserByIAM;
    private final testResultRepository testResultRepository;
    private final testResultDetailRepository testResultDetailRepository;
    private final flaggingSetRepository flaggingSetRepository;
    private final AuditLogService auditLogService;

    @Transactional
    public testOrderResponse createTestOrders(
            TestOrderRequest testOrderRequests,
            Long patientId
    ) throws Exception {

        if (testOrderRequests == null) {
            return new testOrderResponse();
        }

        Patient patient = patientsRepository.findById(patientId)
                .orElseThrow(() -> new NoSuchElementException("Patient not found with id: " + patientId));

        Long creatorUserId = getUserByIAM.getUserByToken().getId();
        userResponse user = getUserByIAM.getUserById(patient.getPatientId());

        // Tạo TestOrder
        TestOrder order = new TestOrder();
        order.setPatient(patient);
        order.setCreatorUserId(creatorUserId);
        order.setNotes(testOrderRequests.getNotes());
        order.setIsActive(true);
        order.setUpdatedAt(LocalDateTime.now());
        order.setConductorUserId(null);
        order.setReviewerUserId(null);
        order.setStatus(OrderStatus.PENDING);

        if (testOrderRequests.getTestDate() != null && !testOrderRequests.getTestDate().isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                order.setCreatedAt(LocalDateTime.parse(testOrderRequests.getTestDate(), formatter));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Date format must be yyyy-MM-dd HH:mm:ss");
            }
        } else {
            order.setCreatedAt(LocalDateTime.now());
        }

        order = testOrderRepository.save(order);

        // Tạo test result + detail nếu có parameter
        if (testOrderRequests.getTestParameterIds() != null && !testOrderRequests.getTestParameterIds().isEmpty()) {

            TestResult result = new TestResult();
            result.setTestOrder(order);
            result.setCreatedAt(LocalDateTime.now());
            result.setIsActive(true);
            result = testResultRepository.save(result);

            List<TestResultDetail> details = new ArrayList<>();

            for (Long paramId : testOrderRequests.getTestParameterIds()) {
                FlaggingSet flag = flaggingSetRepository.findById(paramId)
                        .orElseThrow(() -> new RuntimeException("Flagging Set not found with id: " + paramId));

                TestResultDetail d = new TestResultDetail();
                d.setTestResult(result);
                d.setFlaggingSet(flag);
                d.setUnit(flag.getUnit());

                boolean isMale = user != null && "MALE".equalsIgnoreCase(user.getGender());
                d.setMinRefValue(isMale ? flag.getRangeLowMale() : flag.getRangeLowFemale());
                d.setMaxRefValue(isMale ? flag.getRangeHighMale() : flag.getRangeHighFemale());

                if (d.getMinRefValue() != null && d.getMaxRefValue() != null) {
                    d.setRefRangeDisplay(d.getMinRefValue() + " - " + d.getMaxRefValue());
                }

                d.setIsActive(true);
                d.setIsAbnormal(false);
                d.setIsManuallyUpdated(false);
                d.setCreatedAt(LocalDateTime.now());

                details.add(d);
            }

            testResultDetailRepository.saveAll(details);
        }

        auditLogService.createAudiLog(patient.getUserId(), "CREATE TEST ORDER",
                LocalDateTime.now(), "Create new test order", creatorUserId);

        return mapToResponse(order);
    }

    public testOrderResponse mapToResponse(TestOrder order) {
        List<TestResultDetailDTO> resultDTOs = new ArrayList<>();
        List<TestResult> results = testResultRepository.findByTestOrder(order);

        for (TestResult result : results) {
            if (result.getDetails() != null) {
                for (TestResultDetail detail : result.getDetails()) {

                    String code = (detail.getFlaggingSet() != null) ? detail.getFlaggingSet().getCode() : "";
                    String name = (detail.getFlaggingSet() != null) ? detail.getFlaggingSet().getName() : "Unknown Parameter";

                    resultDTOs.add(TestResultDetailDTO.builder()
                            .id(detail.getId())
                            .testCode(code)
                            .testName(name)
                            .valueNumeric(detail.getValueNumeric())
                            .valueString(detail.getValueString())
                            .unit(detail.getUnit())
                            .refRangeDisplay(detail.getRefRangeDisplay())
                            .isAbnormal(detail.getIsAbnormal())
                            .flagCode(detail.getFlagCode())
                            .isManuallyUpdated(detail.getIsManuallyUpdated())
                            .build());
                }
            }
        }

        return testOrderResponse.builder()
                .testOrderId(order.getTestOrderId())
                .patientId(order.getPatient().getPatientId())
                .creatorUserId(order.getCreatorUserId())
                .conductorUserId(order.getConductorUserId())
                .notes(order.getNotes())
                .status(order.getStatus())
                .testDate(order.getCreatedAt())
                .completedDate(order.getUpdatedAt())
                .build();
    }

    public testOrderResponse getTestOrderByIdUser(Long patientId){
        TestOrder order = testOrderRepository.findByPatientId(patientId);
        if(order == null){
            return null;
        }

        userResponse actor = getUserByIAM.getUserByToken();
        Long userID = getUserByIAM.getUserById(order.getPatient().getUserId()).getId();

        auditLogService.createAudiLog(userID, "GET TEST ORDER", LocalDateTime.now(), "Get test order service by id", actor.getId());
        return mapToResponse(order);
    }

    public List<testOrderResponse> getAllTestOrder(){
        List<TestOrder> listTestOrder = testOrderRepository.findAll();
        List<testOrderResponse> list = new ArrayList<>();
        for(TestOrder listTest : listTestOrder){
            testOrderResponse newTestOrderResponse = mapToResponse(listTest);
            list.add(newTestOrderResponse);
            userResponse actor = getUserByIAM.getUserByToken();
            Long userID = getUserByIAM.getUserById(listTest.getPatient().getUserId()).getId();

            auditLogService.createAudiLog(userID, "GET TEST ORDER", LocalDateTime.now(), "Get test order service by id", actor.getId());
        }
        return list;
    }

    @Transactional
    public void updateTestOrder(Long testOrderId, updateTestOrderRequest req) {
        TestOrder testOrder = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found"));

        boolean isLocked = testOrder.getStatus() == OrderStatus.COMPLETED ||
                testOrder.getStatus() == OrderStatus.REVIEWED;

        if (isLocked && req.getTestParameterIds() != null) {
            throw new IllegalStateException("Không thể thay đổi chỉ định xét nghiệm khi đơn hàng đã hoàn thành hoặc đã duyệt.");
        }

        if (req.getNotes() != null) {
            testOrder.setNotes(req.getNotes());
        }

        if (req.getReviewer_user_id() != null) {
            testOrder.setReviewerUserId(req.getReviewer_user_id());
        }

        if (req.getTestDate() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            testOrder.setCreatedAt(LocalDateTime.parse(req.getTestDate(), formatter));
        }

        if (isLocked) {
            testOrderRepository.save(testOrder);
            return;
        }

        TestResult mainResult = testOrder.getTestResults().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Data integrity error: Order has no result container"));

        List<TestResultDetail> currentDetails = mainResult.getDetails();
        List<Long> newFlaggingSetIds = req.getTestParameterIds();

        currentDetails.removeIf(detail -> {
            Long currentParamId = detail.getFlaggingSet().getParameterId();

            if (!newFlaggingSetIds.contains(currentParamId)) {
                if (detail.getValueNumeric() != null || (detail.getValueString() != null && !detail.getValueString().isEmpty())) {
                    throw new IllegalStateException("Không thể hủy xét nghiệm " + detail.getFlaggingSet().getParameterId() + " vì đã có kết quả.");
                }
                TestResultDetail testResultDetail = testResultDetailRepository.findById(detail.getId()).orElseThrow(() -> new NoSuchElementException("Can't not find this test result detail"));
                testResultDetail.setIsActive(false);
                testResultDetailRepository.save(testResultDetail);
                return true;
            }
            return false;
        });

        Set<Long> existingIds = currentDetails.stream()
                .map(d -> d.getFlaggingSet().getParameterId())
                .collect(Collectors.toSet());

        System.out.println("existing bắt đc nè : " + existingIds);

        Long patientId = testOrder.getPatient().getUserId();
        userResponse user = getUserByIAM.getUserById(patientId);
        String patientGender = user.getGender();

        for (Long newId : newFlaggingSetIds) {
            if (!existingIds.contains(newId)) {
                FlaggingSet flagSet = flaggingSetRepository.findById(newId)
                        .orElseThrow(() -> new NoSuchElementException("FlaggingSet ID " + newId + " not found"));

                TestResultDetail newDetail = new TestResultDetail();
                newDetail.setTestResult(mainResult);
                newDetail.setFlaggingSet(flagSet);

                newDetail.setUnit(flagSet.getUnit());

                if ("MALE".equalsIgnoreCase(patientGender) || "NAM".equalsIgnoreCase(patientGender)) {
                    newDetail.setMinRefValue(flagSet.getRangeLowMale());
                    newDetail.setMaxRefValue(flagSet.getRangeHighMale());
                } else {
                    newDetail.setMinRefValue(flagSet.getRangeLowFemale());
                    newDetail.setMaxRefValue(flagSet.getRangeHighFemale());
                }

                String refDisplay = String.format("%.1f - %.1f", newDetail.getMinRefValue(), newDetail.getMaxRefValue());
                newDetail.setRefRangeDisplay(refDisplay);

                newDetail.setIsActive(true);
                newDetail.setCreatedAt(LocalDateTime.now());
                newDetail.setIsManuallyUpdated(false);

                currentDetails.add(newDetail);
            }
        }

        testOrderRepository.save(testOrder);

        userResponse actor = getUserByIAM.getUserByToken();
        Long userID = getUserByIAM.getUserById(testOrder.getPatient().getUserId()).getId();

        auditLogService.createAudiLog(userID, "UPDATE TEST ORDER", LocalDateTime.now(), "Update test order service", actor.getId());
    }

    @Transactional
    public void updatePendingTestOrder(Long testOrderId, OrderStatus orderStatus){
        if(orderStatus.equals(OrderStatus.PENDING) || orderStatus.equals(OrderStatus.CANCELLED)){
            throw new IllegalStateException("Không thể sửa thông tin PENDING hoặc CANCELLED");
        }
        TestOrder testOrder = testOrderRepository.findById(testOrderId).orElseThrow(() -> new NoSuchElementException("Test order not found"));

        if(testOrder.getStatus().equals(OrderStatus.REVIEWED    )){
            throw new IllegalStateException("Không thể sửa thông tin khi đã được REVIEWED");
        }

        TestResult testResult = testOrder.getTestResults().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Data integrity error: Order has no result container"));

        boolean hasAnyResult = true;

        List<TestResultDetail> testResultDetailList = testResult.getDetails();
        for(TestResultDetail testResultDetail : testResultDetailList){
            if(testResultDetail.getValueNumeric() == null){
                String valueStr = testResultDetail.getValueString();
                if (valueStr == null || valueStr.isEmpty()) {
                    hasAnyResult = false;
                    break;
                }
            }
        }

        if (!hasAnyResult) {
            throw new IllegalStateException("Không thể cập nhật vì chưa có kết quả xét nghiệm nào.");
        }

        userResponse actor = getUserByIAM.getUserByToken();
        Long userID = getUserByIAM.getUserById(testOrder.getPatient().getUserId()).getId();

        testOrder.setStatus(orderStatus);
        testOrder.setUpdatedAt(LocalDateTime.now());

        if(orderStatus.equals(OrderStatus.REVIEWED)){
            testOrder.setReviewerUserId(actor.getId());
        }

        testOrderRepository.save(testOrder);

        auditLogService.createAudiLog(userID, "UPDATE STATUS TEST ORDER", LocalDateTime.now(), "Update status test order", actor.getId());
    }

    @Transactional
    public void deleteTestOrder(Long testOrderId) {
        TestOrder order = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found"));

        if (order.getStatus() == OrderStatus.COMPLETED ||
                order.getStatus() == OrderStatus.REVIEWED) {
            throw new IllegalStateException("Không thể xóa đơn xét nghiệm đã hoàn thành hoặc đã duyệt.");
        }

        TestResult result = order.getTestResults().stream()
                .findFirst()
                .orElse(null);

        if (result != null) {
            boolean hasAnyResult = result.getDetails().stream().anyMatch(
                    d -> d.getValueNumeric() != null ||
                            (d.getValueString() != null && !d.getValueString().isEmpty())
            );

            if (hasAnyResult) {
                throw new IllegalStateException("Không thể xóa vì đã có kết quả xét nghiệm.");
            }

            result.getDetails().forEach(d -> d.setIsActive(false));
            testResultDetailRepository.saveAll(result.getDetails());

            result.setIsActive(false);
            testResultRepository.save(result);
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setIsActive(false);
        testOrderRepository.save(order);

        Long actorId = getUserByIAM.getUserByToken().getId();
        Long userID = getUserByIAM.getUserById(order.getPatient().getUserId()).getId();
        auditLogService.createAudiLog(userID,
                "DELETE TEST ORDER",
                LocalDateTime.now(),
                "Deleted test order",
                actorId);
    }

    public List<FlaggingResponse> getAllFlagging(){
        List<FlaggingSet> list = flaggingSetRepository.findAll();
        List<FlaggingResponse> listResponse = new ArrayList<>();
        for(FlaggingSet listFlag : list){
            FlaggingResponse newFlagingResponse = mapFlagging(listFlag);
            listResponse.add(newFlagingResponse);
        }
        return listResponse;
    }

    private FlaggingResponse mapFlagging(FlaggingSet flaggingSet){
        return FlaggingResponse.builder()
                .parameterId(flaggingSet.getParameterId())
                .code(flaggingSet.getCode())
                .dataType(flaggingSet.getDataType())
                .description(flaggingSet.getDescription())
                .unit(flaggingSet.getUnit())
                .testing_machine(flaggingSet.getTesting_machine())
                .rangeHighFemale(flaggingSet.getRangeHighFemale())
                .rangeLowFemale(flaggingSet.getRangeLowFemale())
                .rangeHighMale(flaggingSet.getRangeHighMale())
                .rangeLowMale(flaggingSet.getRangeLowMale())
                .isActive(flaggingSet.getIsActive())
                .name(flaggingSet.getName())
                .build();
    }
}