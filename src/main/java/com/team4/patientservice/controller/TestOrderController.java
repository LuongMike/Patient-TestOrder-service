package com.team4.patientservice.controller;

import com.team4.patientservice.dto.patients.request.TestOrderRequest;
import com.team4.patientservice.dto.patients.request.updateTestOrderRequest;
import com.team4.patientservice.dto.patients.response.testOrderResponse;
import com.team4.patientservice.dto.patients.response.FlaggingResponse;
import com.team4.patientservice.model.OrderStatus;
import com.team4.patientservice.service.Patients.TestOrderService;
import com.team4.patientservice.service.TestOrderExportService;
import com.team4.patientservice.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test_orders")
@RequiredArgsConstructor
public class TestOrderController {

    private final TestOrderService testOrderService;

    private final TestOrderExportService testOrderExportService;

    @PostMapping("/create_test_order/{patientId}")
    public ResponseEntity<?> createTestOrder(@RequestBody TestOrderRequest testOrderRequests, @PathVariable("patientId") Long patientId){
        try {
            testOrderResponse savedOrders = testOrderService.createTestOrders(testOrderRequests, patientId);

            return ResponseEntity.status(200).body(savedOrders);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/update_test_order/{testOrderId}")
    public ResponseEntity<?> updateTestOrder(@RequestBody updateTestOrderRequest updateTestOrderRequest, @PathVariable("testOrderId") Long testOrderId){
        try {
            testOrderService.updateTestOrder(testOrderId, updateTestOrderRequest);

            return ResponseEntity.status(200).body("Update success");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/get_by_patient/{patientId}")
    public ResponseEntity<?> getTestOrderByPatient(@PathVariable("patientId") Long patientId){
        try {
            List<testOrderResponse> orders = testOrderService.getTestOrderByIdUser(patientId);
            if(orders == null || orders.isEmpty()){
                // Có thể trả về 200 [] hoặc 404 tùy quy ước. Ở đây trả 200 cho thân thiện
                return ResponseEntity.ok(List.of());
            }
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<testOrderResponse>> getAllTestOrders(){
        List<testOrderResponse> orders = testOrderService.getAllTestOrder();
        return ResponseEntity.ok(orders);
    }

    @PatchMapping("/update_status/{testOrderId}")
    public ResponseEntity<?> updatePendingOrderStatus(@PathVariable("testOrderId") Long testOrderId,
                                                      @RequestParam("status") OrderStatus status){
        try {
            testOrderService.updatePendingTestOrder(testOrderId, status);
            return ResponseEntity.ok("Update status success");
        } catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{testOrderId}")
    public ResponseEntity<?> deleteTestOrder(@PathVariable("testOrderId") Long testOrderId){
        try {
            testOrderService.deleteTestOrder(testOrderId);
            return ResponseEntity.ok("Delete success");
        } catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/Flagging")
    public ResponseEntity<ApiResponse<List<FlaggingResponse>>> getAllFlagging(){
        List<FlaggingResponse> listFlagging = testOrderService.getAllFlagging();
        ApiResponse<List<FlaggingResponse>> response;
        if(listFlagging.isEmpty()){
            response = new ApiResponse<>(201, "No data", null);
        }else {
            response = new ApiResponse<>(200, "Get All Flagging Success", listFlagging);
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    public ResponseEntity<Resource> exportTestOrders(
            @RequestParam(required = false) List<Long> ids,
            @RequestParam(required = false) String fileName
    ) {

        Resource excelFile = testOrderExportService.exportTestOrders(ids, fileName);

        // Generate or validate file name
        String finalName = (fileName == null || fileName.isBlank())
                ? testOrderExportService.generateDefaultFileName()
                : testOrderExportService.validateAndFormatName(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + finalName + ".xlsx\"")
                .body(excelFile);
    }


}
