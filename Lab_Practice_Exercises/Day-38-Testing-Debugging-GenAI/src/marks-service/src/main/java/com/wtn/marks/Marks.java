package com.wtn.marks;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"}))
public class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long markId;
    @NotNull
    private Long studentId;
    @NotNull
    private Long courseId;
    @Min(0) @Max(100)
    private int score;

    public Long getMarkId() { return markId; }
    public void setMarkId(Long markId) { this.markId = markId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
