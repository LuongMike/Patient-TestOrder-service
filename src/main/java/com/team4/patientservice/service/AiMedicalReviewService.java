package com.team4.patientservice.service;

import com.team4.patientservice.model.Patient;
import com.team4.patientservice.model.TestOrder;
import com.team4.patientservice.model.TestResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiMedicalReviewService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.url}")
    private String apiUrl;

    public String analyzeTestOrder(TestOrder order, Patient patient){
        String prompt = buildPrompt(order,patient);

        return callGeminiApi(prompt);
    }

    private String callGeminiApi(String promptText){
        //URL gemini
        String finalUrl = apiUrl + "?key=" + apiKey;

        //Header
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        //BODY
        //{ "contents": [ { "parts": [ { "text": "Nội dung prompt..." } ] } ] }
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", promptText);

        Map<String, Object> parts = new HashMap<>();
        parts.put("parts", List.of(textPart));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(parts));

        //Packaging requirements
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        try {
            //send request
            ResponseEntity<Map> response = restTemplate.postForEntity(finalUrl, entity, Map.class);

            if (response.getBody() != null && response.getBody().containsKey("candidates")){
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.getBody().get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> resParts = (List<Map<String, Object>>) content.get("parts");
                    if (!resParts.isEmpty()) {
                        return (String) resParts.get(0).get("text");
                    }
                }
            }
            return "AI không phản hồi nội dung.";
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Gọi AI thất bại: " + e.getMessage());
        }
    }

    private String buildPrompt(TestOrder order, Patient patient){

        int age = calculateAge(patient.getDateOfBirth());
        String ageDisplay = (age > 0) ? String.valueOf(age) : "N/A";

        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là một chuyên gia y tế AI. Hãy xem xét kết quả xét nghiệm sau:\n");
        sb.append("Bệnh nhân: (Ẩn danh)")
                .append(", Giới tính: ").append(patient.getGender())
                .append(", Tuổi: ").append(ageDisplay).append("\n");
        sb.append("Kết quả xét nghiệm:\n");
        if (order.getTestResults() != null) {
            for (TestResult result : order.getTestResults()) {
                if (Boolean.TRUE.equals(result.getIsActive())) {
                    sb.append("- ").append(result.getFlaggingSet().getName())
                            .append(": ").append(result.getValueNumeric() != null ? result.getValueNumeric() : result.getValueString())
                            .append(" ").append(result.getUnit())
                            .append(" (Range: ").append(result.getRefRangeDisplay()).append(")")
                            .append(" Flag: ").append(result.getFlagCode()).append("\n");
                }
            }
        }
        sb.append("\n\nYêu cầu trả về kết quả dạng văn bản dễ đọc (KHÔNG dùng JSON), theo cấu trúc sau:\n");
        sb.append("1. TỔNG QUAN: Nhận xét chung về tình trạng.\n");
        sb.append("2. PHÂN TÍCH CHI TIẾT: Chỉ liệt kê các chỉ số BẤT THƯỜNG (nếu có) và giải thích ý nghĩa lâm sàng ngắn gọn phù hợp với tuổi/giới tính.\n");
        sb.append("3. KHUYẾN NGHỊ: Đề xuất cho bác sĩ (xét nghiệm thêm, theo dõi, v.v.).\n");
        sb.append("Lưu ý: Ngôn ngữ y khoa chính xác, giọng văn khách quan.");

        return sb.toString();
    }

    /**
     * Hàm tính tuổi từ LocalDateTime (DateOfBirth)
     */
    private int calculateAge(LocalDateTime dateOfBirth) {
        if (dateOfBirth == null) {
            return 0;
        }

        LocalDate birthDate = dateOfBirth.toLocalDate();
        LocalDate currentDate = LocalDate.now();

        if (birthDate.isAfter(currentDate)) {
            return 0;
        }

        return Period.between(birthDate, currentDate).getYears();
    }
}
