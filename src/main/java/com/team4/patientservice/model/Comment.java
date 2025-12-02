package com.team4.patientservice.model;

import com.team4.patientservice.dto.UserDTO;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comment")
@IdClass(CommentId.class)
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Comment {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "testOrderId", referencedColumnName = "testOrderId", nullable = false)
    private TestOrder testOrder;

    @Id
    @Column(name = "createAt")
    private LocalDateTime createAt;

  @Column(name = "userId")
  private long userId;

    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "rate", nullable = false )
    private double rate;


}
