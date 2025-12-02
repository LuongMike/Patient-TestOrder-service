package com.team4.patientservice.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class CommentId implements Serializable {

    private Long testOrder;
    private LocalDateTime createAt;

    public CommentId() {}

    public CommentId(Long testOrder, LocalDateTime createAt) {
        this.testOrder = testOrder;
        this.createAt = createAt;
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CommentId)) return false;
        CommentId that = (CommentId) o;
        return Objects.equals(testOrder, that.testOrder) &&
                Objects.equals(createAt, that.createAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(testOrder, createAt);
    }
}
