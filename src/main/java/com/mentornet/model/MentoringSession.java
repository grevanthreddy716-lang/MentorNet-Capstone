package com.mentornet.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="sessions", indexes={@Index(name="idx_sessions_mentor_status",columnList="mentor_id,status"),@Index(name="idx_sessions_student_date",columnList="student_id,session_date")})
public class MentoringSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="mentor_id",nullable=false) private User mentor;
    @ManyToOne(optional=false) @JoinColumn(name="student_id",nullable=false) private User student;
    @Column(name="session_date",nullable=false) private LocalDateTime sessionDate;
    @Column(nullable=false,length=1000) private String agenda;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private SessionStatus status=SessionStatus.PENDING;
    @Column(length=2000) private String feedback;
    protected MentoringSession() {}
    public MentoringSession(User mentor,User student,LocalDateTime sessionDate,String agenda){this.mentor=mentor;this.student=student;this.sessionDate=sessionDate;this.agenda=agenda;}
    public Long getId(){return id;} public User getMentor(){return mentor;} public User getStudent(){return student;} public LocalDateTime getSessionDate(){return sessionDate;} public String getAgenda(){return agenda;} public SessionStatus getStatus(){return status;} public String getFeedback(){return feedback;}
    public void setStatus(SessionStatus status){this.status=status;} public void setSessionDate(LocalDateTime date){this.sessionDate=date;} public void setFeedback(String feedback){this.feedback=feedback;}
}
