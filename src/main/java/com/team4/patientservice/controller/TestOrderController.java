package com.team4.patientservice.controller;

import com.team4.patientservice.dto.patients.request.TestOrderRequest;
import com.team4.patientservice.dto.patients.request.updateTestOrderRequest;
import com.team4.patientservice.dto.patients.response.FlaggingResponse;
import com.team4.patientservice.dto.patients.response.testOrderResponse;
import com.team4.patientservice.model.OrderStatus;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.repository.TestOrderRepository;
import com.team4.patientservice.service.TestOrderExportService;
import com.team4.patientservice.service.TestOrderPdfService;
import com.team4.patientservice.service.TestOrderService;
import com.team4.patientservice.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/test_orders")
@RequiredArgsConstructor
public class TestOrderController {

    private final TestOrderService testOrderService;
    private final TestOrderRepository testOrderRepository;
    private final TestOrderPdfService pdfService;
    private final TestOrderExportService testOrderExportService;

    @PostMapping("/create_test_order/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR')")
    public ResponseEntity<testOrderResponse> createTestOrder(@RequestBody TestOrderRequest testOrderRequests,
                                                             @PathVariable("patientId") Long patientId) throws Exception {
        return ResponseEntity.ok(testOrderService.createTestOrders(testOrderRequests, patientId));
    }

    @PatchMapping("/update_test_order/{testOrderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR')")
    public ResponseEntity<String> updateTestOrder(@RequestBody updateTestOrderRequest req,
                                                  @PathVariable("testOrderId") Long testOrderId) {
        testOrderService.updateTestOrder(testOrderId, req);
        return ResponseEntity.ok("Update success");
    }

    @GetMapping("/get_by_patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN', 'PATIENT')")
    public ResponseEntity<List<testOrderResponse>> getTestOrderByPatient(@PathVariable("patientId") Long patientId) {
        List<testOrderResponse> orders = testOrderService.getTestOrderByIdUser(patientId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<List<testOrderResponse>> getAllTestOrders() {
        return ResponseEntity.ok(testOrderService.getAllTestOrder());
    }

    @PatchMapping("/update_status/{testOrderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<String> updatePendingOrderStatus(@PathVariable("testOrderId") Long testOrderId,
                                                           @RequestParam("status") OrderStatus status) {
        testOrderService.updatePendingTestOrder(testOrderId, status);
        return ResponseEntity.ok("Update status success");
    }

    @DeleteMapping("/delete/{testOrderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteTestOrder(@PathVariable("testOrderId") Long testOrderId) {
        testOrderService.deleteTestOrder(testOrderId);
        return ResponseEntity.ok("Delete success");
    }

    @GetMapping("/Flagging")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN')")
    public ResponseEntity<ApiResponse<List<FlaggingResponse>>> getAllFlagging() {
        List<FlaggingResponse> listFlagging = testOrderService.getAllFlagging();
        return ResponseEntity.ok(new ApiResponse<>(200, "Get All Flagging Success", listFlagging));
    }

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR')")
    public ResponseEntity<Resource> exportTestOrders(
            @RequestParam(required = false) List<Long> ids,
            @RequestParam(required = false) String fileName
    ) {
        Resource excelFile = testOrderExportService.exportTestOrders(ids, fileName);
        String finalName = (fileName == null || fileName.isBlank())
                ? testOrderExportService.generateDefaultFileName()
                : testOrderExportService.validateAndFormatName(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + finalName + ".xlsx\"")
                .body(excelFile);
    }

    @PostMapping("/{testOrderId}/ai-review")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR')")
    public ResponseEntity<ApiResponse<Void>> triggerAiReview(@PathVariable("testOrderId") Long testOrderId) {
        testOrderService.performAiReview(testOrderId);
        return ResponseEntity.ok(new ApiResponse<>(200, "AI Review hoàn tất thành công!", null));
    }

    @GetMapping("/{id}/export-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN', 'PATIENT')")
    public ResponseEntity<InputStreamResource> exportPdf(@PathVariable Long id) {
        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Order not found"));

        ByteArrayInputStream bis = pdfService.exportTestOrderToPdf(order);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=test_result_" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/{testOrderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_SUPERVISOR', 'LAB_TECHNICIAN', 'PATIENT')")
    public ResponseEntity<testOrderResponse> getTestOrderDetail(@PathVariable("testOrderId") Long testOrderId) {
        return ResponseEntity.ok(testOrderService.getTestOrderById(testOrderId));
    }
}