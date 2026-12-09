package com.mentornet.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="goals", indexes=@Index(name="idx_goals_student_status",columnList="student_id,status"))
public class Goal {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="student_id",nullable=false) private User student;
    @Column(name="goal_title",nullable=false,length=180) private String goalTitle;
    @Column(name="target_date",nullable=false) private LocalDate targetDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private GoalStatus status=GoalStatus.IN_PROGRESS;
    protected Goal() {}
    public Goal(User student,String title,LocalDate targetDate){this.student=student;this.goalTitle=title;this.targetDate=targetDate;}
    public Long getId(){return id;} public User getStudent(){return student;} public String getGoalTitle(){return goalTitle;} public LocalDate getTargetDate(){return targetDate;} public GoalStatus getStatus(){return status;} public void setStatus(GoalStatus status){this.status=status;}
}
