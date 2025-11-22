package com.team4.patientservice.service.Patients;

import com.team4.patientservice.dto.patients.request.testOrderCommentRequest;
import com.team4.patientservice.dto.patients.response.testOrderCommentResponse;
import com.team4.patientservice.dto.user.response.userResponse;
import com.team4.patientservice.model.TestOrderEntity.TestOrder;
import com.team4.patientservice.model.TestOrderEntity.TestOrderComment;
import com.team4.patientservice.model.TestOrderEntity.TestResultDetail;
import com.team4.patientservice.repository.TestOrder.testOrderCommentRepository;
import com.team4.patientservice.repository.TestOrder.testOrderRepository;
import com.team4.patientservice.repository.TestOrder.testResultDetailRepository;
import com.team4.patientservice.utils.getUserByIAM;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class testOrderCommentService {
    private final testOrderCommentRepository testOrderCommentRepository;
    private final getUserByIAM getUserByIAM;
    private final testOrderRepository testOrderRepository;
    private final testResultDetailRepository testResultDetailRepository;
    private final AuditLogService auditLogService;

    public testOrderCommentResponse createCommentTestOrder(testOrderCommentRequest testOrderCommentRequest, Long orderId){
        userResponse user = getUserByIAM.getUserByToken();
        TestOrder testOrder = testOrderRepository.findById(orderId).orElseThrow(() -> new NoSuchElementException("Can't not find this order"));
        List<TestOrderComment> listTestOrder = testOrder.getComments();
        boolean checkUserComment = true;
        for(TestOrderComment testOrderComment : listTestOrder){
            if(testOrderComment.getAuthorId().equals(user.getId())){
                checkUserComment = false;
                break;
            }
        }

        if(!checkUserComment){
            throw new IllegalStateException("Người dùng đã có đánh giá rồi không đánh giá được thêm lần nữa");
        }

        TestOrderComment newTestOrderComment = new TestOrderComment();
        newTestOrderComment.setContent(testOrderCommentRequest.getContent());
        newTestOrderComment.setRate(testOrderCommentRequest.getRate());
        newTestOrderComment.setAuthorId(user.getId());
        newTestOrderComment.setCreatedAt(LocalDateTime.now());
        newTestOrderComment.setUpdatedAt(LocalDateTime.now());
        newTestOrderComment.setStatus(true);
        newTestOrderComment.setTestOrder(testOrder);

        testOrderCommentRepository.save(newTestOrderComment);

        auditLogService.createAudiLog(newTestOrderComment.getCommentId(), "CREATE COMMENT", LocalDateTime.now(),
                "Create new comment by user", user.getId());

        return mapTestOrder(newTestOrderComment);
    }

    public testOrderCommentResponse createCommentTestResultDetail(testOrderCommentRequest testOrderCommentRequest, Long testResultId){
        userResponse user = getUserByIAM.getUserByToken();
        TestResultDetail testResultDetail = testResultDetailRepository.findById(testResultId).orElseThrow(() -> new NoSuchElementException("Can't not find this result"));
        List<TestOrderComment> listTestOrder = testResultDetail.getComments();
        boolean checkUserComment = true;
        for(TestOrderComment testOrderComment : listTestOrder){
            if(testOrderComment.getAuthorId().equals(user.getId())){
                checkUserComment = false;
                break;
            }
        }

        if(!checkUserComment){
            throw new IllegalStateException("Người dùng đã có đánh giá rồi không đánh giá được thêm lần nữa");
        }

        TestOrderComment newTestOrderComment = new TestOrderComment();
        newTestOrderComment.setContent(testOrderCommentRequest.getContent());
        newTestOrderComment.setRate(testOrderCommentRequest.getRate());
        newTestOrderComment.setAuthorId(user.getId());
        newTestOrderComment.setCreatedAt(LocalDateTime.now());
        newTestOrderComment.setUpdatedAt(LocalDateTime.now());
        newTestOrderComment.setStatus(true);
        newTestOrderComment.setTestResultDetail(testResultDetail);

        testOrderCommentRepository.save(newTestOrderComment);
        auditLogService.createAudiLog(newTestOrderComment.getCommentId(), "CREATE COMMENT", LocalDateTime.now(),
                "Create new comment by user", user.getId());
        return mapTestOrder(newTestOrderComment);
    }

    private testOrderCommentResponse mapTestOrder(TestOrderComment testOrderComment){
        return testOrderCommentResponse.builder()
                .content(testOrderComment.getContent())
                .rate(testOrderComment.getRate())
                .updateAt(testOrderComment.getUpdatedAt())
                .commentId(testOrderComment.getCommentId())
                .status(testOrderComment.isStatus())
                .build();
    }

    public testOrderCommentResponse updateComment(testOrderCommentRequest testOrderCommentRequest, Long commentId){
        TestOrderComment testOrderComment = testOrderCommentRepository.findById(commentId).orElseThrow(() -> new NoSuchElementException("Can't not find this comment"));
        if(testOrderCommentRequest.getRate() != null){
            testOrderComment.setRate(testOrderCommentRequest.getRate());
        }
        if(testOrderCommentRequest.getContent() != null){
            testOrderComment.setContent(testOrderCommentRequest.getContent());
        }
        testOrderComment.setUpdatedAt(LocalDateTime.now());
        testOrderCommentRepository.save(testOrderComment);
        auditLogService.createAudiLog(commentId, "UPDATE COMMENT", LocalDateTime.now(),
                "Update comment by user", testOrderComment.getAuthorId());
        return mapTestOrder(testOrderComment);
    }

    public List<testOrderCommentResponse> getAllCommentTestOrder(Long orderId) {
        TestOrder testOrder = testOrderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Test order not found"));

        List<TestOrderComment> comments = testOrder.getComments();

        return comments.stream()
                .map(this::mapTestOrder)
                .toList();
    }

    public List<testOrderCommentResponse> getAllCommentTestResultDetail(Long resultId) {
        TestResultDetail testResultDetail = testResultDetailRepository.findById(resultId)
                .orElseThrow(() -> new NoSuchElementException("Test result detail not found"));

        List<TestOrderComment> comments = testResultDetail.getComments();

        return comments.stream()
                .map(this::mapTestOrder)
                .toList();
    }

    public void deleteComment(Long commentId){
        TestOrderComment testOrderComment = testOrderCommentRepository.findById(commentId).orElseThrow(() -> new NoSuchElementException("Can't not find this comment"));
        testOrderComment.setStatus(false);
        testOrderCommentRepository.save(testOrderComment);
    }
}
