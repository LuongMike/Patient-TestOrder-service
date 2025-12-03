package com.team4.patientservice.service;

import com.team4.patientservice.dto.patients.request.TestOrderRequest;
import com.team4.patientservice.dto.patients.request.updateTestOrderRequest;
import com.team4.patientservice.dto.patients.response.FlaggingResponse;
import com.team4.patientservice.dto.patients.response.testOrderResponse;
import com.team4.patientservice.dto.response.UserResponse;
import com.team4.patientservice.model.*;
import com.team4.patientservice.model.OrderStatus;

import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.repository.FlaggingSetRepository;
import com.team4.patientservice.repository.PatientRepository;
import com.team4.patientservice.repository.TestResultRepository;
import com.team4.patientservice.utils.getUserByIAM;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientRepository patientsRepository;
    private final getUserByIAM getUserByIAM;
    private final TestResultRepository testResultRepository;
    private final FlaggingSetRepository flaggingSetRepository;
    private final AuditLogService auditLogService;
    private final AiMedicalReviewService aiMedicalReviewService;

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
        UserResponse user = null;
        if (patient.getUserId() != null) {
            try {
                user = getUserByIAM.getUserById(patient.getUserId());
            } catch (Exception e) {
                log.warn("Không thể lấy thông tin User từ IAM cho Patient ID: {}", patientId);
            }
        }
        // Tạo TestOrder
        TestOrder order = new TestOrder();
        order.setPatient(patient);
        order.setCreatorUserId(creatorUserId);
        order.setNotes(testOrderRequests.getNotes());
        order.setIsActive(true);
        order.setUpdatedAt(LocalDateTime.now());
        order.setConductorUserId(null);
        order.setReviewerUserId(null);
        order.setStatus(com.team4.patientservice.model.OrderStatus.PENDING);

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

        // --- THÊM MỚI: Sinh Barcode ---
        // Format: YYYYMMDD + Random 4 số (Ví dụ: 20231203-1234)
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomSuffix = String.format("%04d", new Random().nextInt(10000));
        order.setSampleId(today + "-" + randomSuffix);

        order = testOrderRepository.save(order);

        // Tạo test results trực tiếp nếu có parameter
        if (testOrderRequests.getTestParameterIds() != null && !testOrderRequests.getTestParameterIds().isEmpty()) {

            List<TestResult> results = new ArrayList<>();

            for (Long paramId : testOrderRequests.getTestParameterIds()) {
                FlaggingSet flag = flaggingSetRepository.findById(paramId)
                        .orElseThrow(() -> new RuntimeException("Flagging Set not found with id: " + paramId));

                TestResult result = new TestResult();
                result.setTestOrder(order);
                result.setFlaggingSet(flag);
                result.setUnit(flag.getUnit());

                boolean isMale = false;
                if (user != null && user.getGender() != null) {
                    isMale = "MALE".equalsIgnoreCase(user.getGender().name());
                }

                result.setMinRefValue(isMale ? flag.getRangeLowMale() : flag.getRangeLowFemale());
                result.setMaxRefValue(isMale ? flag.getRangeHighMale() : flag.getRangeLowMale());

                if (result.getMinRefValue() != null && result.getMaxRefValue() != null){
                    result.setRefRangeDisplay(result.getMinRefValue() + " - " + result.getMaxRefValue());
                }

                result.setIsActive(true);
                result.setIsAbnormal(false);
                result.setIsManuallyUpdated(false);
                result.setCreatedAt(LocalDateTime.now());


                results.add(result);
            }

            testResultRepository.saveAll(results);
        }

        auditLogService.saveLog(ActionType.CREATE, "TEST_ORDER", order.getTestOrderId(), "Tạo chỉ định xét nghiệm mới");

        return mapToResponse(order);
    }

    public testOrderResponse mapToResponse(TestOrder order) {
        return testOrderResponse.builder()
                .testOrderId(order.getTestOrderId())
                .patientId(order.getPatient().getId())
                .creatorUserId(order.getCreatorUserId())
                .conductorUserId(order.getConductorUserId())
                .notes(order.getNotes())
                .status(order.getStatus())
                .testDate(order.getCreatedAt())
                .completedDate(order.getUpdatedAt())
                .build();
    }

    public List<testOrderResponse> getTestOrderByIdUser(Long patientId){
        List<TestOrder> orders = testOrderRepository.findByPatientId(patientId);
        if(orders == null || orders.isEmpty()){
            return new ArrayList<>();
        }

        // Log access (chỉ log 1 lần đại diện hoặc log từng cái tùy nhu cầu)
        auditLogService.saveLog(ActionType.GET, "TEST_ORDER", patientId, "Get all test orders for patient: " + patientId);

        return orders.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<testOrderResponse> getAllTestOrder() {
        List<TestOrder> listTestOrder = testOrderRepository.findAll();

        auditLogService.saveLog(ActionType.GET, "TEST_ORDER", 0L, "User viewed ALL test orders list (Total: " + listTestOrder.size() + ")");

        List<testOrderResponse> list = new ArrayList<>();
        for (TestOrder listTest : listTestOrder) {
            list.add(mapToResponse(listTest));
        }
        return list;
    }

    @Transactional
    public void updateTestOrder(Long testOrderId, updateTestOrderRequest req) {
        TestOrder testOrder = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found"));

        boolean isLocked = testOrder.getStatus() == com.team4.patientservice.model.OrderStatus.COMPLETED ||
                testOrder.getStatus() == com.team4.patientservice.model.OrderStatus.REVIEWED;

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

        List<TestResult> currentResults = testOrder.getTestResults();
        List<Long> newFlaggingSetIds = req.getTestParameterIds();

        // Deactivate results that are no longer in the request
        currentResults.forEach(result -> {
            Long currentParamId = result.getFlaggingSet().getParameterId();
            if (!newFlaggingSetIds.contains(currentParamId)){
                if (result.getValueNumeric() != null || (result.getValueString() != null && !result.getValueString().isEmpty())){
                    throw new IllegalStateException("Không thể hủy xét nghiệm " + result.getFlaggingSet().getParameterId() + " vì đã có kết quả.");
                }
                result.setIsActive(false);
            }
        });


        Set<Long> existingIds = currentResults.stream()
                .map(d -> d.getFlaggingSet().getParameterId())
                .collect(Collectors.toSet());

        Long patientId = testOrder.getPatient().getUserId();
        UserResponse user = getUserByIAM.getUserById(patientId);
        String patientGender = (user.getGender() != null) ? user.getGender().name() : "OTHER";

        // Create new results for new parameters
        for (Long newId : newFlaggingSetIds) {
            if (!existingIds.contains(newId)) {
                FlaggingSet flagSet = flaggingSetRepository.findById(newId)
                        .orElseThrow(() -> new NoSuchElementException("FlaggingSet ID " + newId + " not found"));

                TestResult newResult = new TestResult();
                newResult.setTestOrder(testOrder);
                newResult.setFlaggingSet(flagSet);
                newResult.setUnit(flagSet.getUnit());

                if ("MALE".equalsIgnoreCase(patientGender) || "NAM".equalsIgnoreCase(patientGender)) {
                    newResult.setMinRefValue(flagSet.getRangeLowMale());
                    newResult.setMaxRefValue(flagSet.getRangeHighMale());
                } else {
                    newResult.setMinRefValue(flagSet.getRangeLowFemale());
                    newResult.setMaxRefValue(flagSet.getRangeHighFemale());
                }

                if (newResult.getMinRefValue() != null && newResult.getMaxRefValue() != null) {
                    String refDisplay = String.format("%.1f - %.1f", newResult.getMinRefValue(), newResult.getMaxRefValue());
                    newResult.setRefRangeDisplay(refDisplay);
                }

                newResult.setIsActive(true);
                newResult.setCreatedAt(LocalDateTime.now());
                newResult.setIsManuallyUpdated(false);

                currentResults.add(newResult);
            }
        }

        testOrderRepository.save(testOrder);

        auditLogService.saveLog(ActionType.UPDATE, "TEST_ORDER", testOrder.getTestOrderId(), "Update test order service");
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

        List<TestResult> testResults = testOrder.getTestResults();
        if (testResults == null || testResults.isEmpty()) {
            throw new IllegalStateException("Không thể cập nhật vì chưa có kết quả xét nghiệm nào.");
        }

        boolean hasAnyResult = false;
        for(TestResult testResult : testResults){
            if(testResult.getValueNumeric() != null || (testResult.getValueString() != null && !testResult.getValueString().isEmpty())) {
                hasAnyResult = true;
                break;
            }
        }

        if (!hasAnyResult) {
            throw new IllegalStateException("Không thể cập nhật vì chưa có kết quả xét nghiệm nào.");
        }

        UserResponse actor = getUserByIAM.getUserByToken();
        testOrder.setStatus(orderStatus);
        testOrder.setUpdatedAt(LocalDateTime.now());

        if(orderStatus.equals(OrderStatus.REVIEWED)){
            testOrder.setReviewerUserId(actor.getId());
        }

        testOrderRepository.save(testOrder);

        auditLogService.saveLog(ActionType.UPDATE, "TEST_ORDER", testOrder.getTestOrderId(), "Update status test order");
    }

    @Transactional
    public void deleteTestOrder(Long testOrderId) {
        TestOrder order = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found"));

        if (order.getStatus() == OrderStatus.COMPLETED ||
                order.getStatus() == OrderStatus.REVIEWED) {
            throw new IllegalStateException("Không thể xóa đơn xét nghiệm đã hoàn thành hoặc đã duyệt.");
        }

        List<TestResult> results = order.getTestResults();

        if (results != null && !results.isEmpty()) {
            boolean hasAnyResult = results.stream().anyMatch(
                    r -> r.getValueNumeric() != null ||
                            (r.getValueString() != null && !r.getValueString().isEmpty())
            );

            if (hasAnyResult) {
                throw new IllegalStateException("Không thể xóa vì đã có kết quả xét nghiệm.");
            }

            results.forEach(r -> r.setIsActive(false));
            testResultRepository.saveAll(results);
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setIsActive(false);
        testOrderRepository.save(order);

        auditLogService.saveLog(ActionType.DELETE, "TEST_ORDER", order.getTestOrderId(), "Deleted test order");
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

    @Transactional
    public void performAiReview(Long testOrderId) {
        // 1. Find test order
        TestOrder testOrder = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found with id: " + testOrderId));

        // 2. Validate: Only review when results are available (COMPLETED) or have been reviewed
        if (testOrder.getStatus() != OrderStatus.COMPLETED && testOrder.getStatus() != OrderStatus.REVIEWED) {
            throw new IllegalStateException("AI chỉ có thể đánh giá các đơn xét nghiệm đã Hoàn thành (Completed).");
        }

        // 3. Call AI
        try {
            String aiResult = aiMedicalReviewService.analyzeTestOrder(testOrder, testOrder.getPatient());

            // 4. Update note of test order
            String currentNote = testOrder.getNotes() != null ? testOrder.getNotes() : "";

            String newNote = currentNote + "\n\n--- AI AUTO REVIEW (" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm dd/MM")) + ") ---\n" + aiResult;

            testOrder.setNotes(newNote);

            // 5. Change status to AI_REVIEWED
            testOrder.setStatus(OrderStatus.AI_REVIEWED);
            testOrder.setUpdatedAt(LocalDateTime.now());

            testOrderRepository.save(testOrder);

            // 6. Write log
            auditLogService.saveLog(ActionType.UPDATE, "TEST_ORDER", testOrderId, "Thực hiện AI Review thành công");

        } catch (Exception e) {
            log.error("Lỗi khi thực hiện AI Review cho đơn: " + testOrderId, e);
            throw new RuntimeException("Lỗi hệ thống AI: " + e.getMessage());
        }
    }

    public testOrderResponse getTestOrderById(Long testOrderId) {
        TestOrder order = testOrderRepository.findById(testOrderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found with id: " + testOrderId));

        // Ghi log truy cập
        auditLogService.saveLog(ActionType.GET, "TEST_ORDER", testOrderId, "View detail test order");

        return mapToResponse(order);
    }
}