package com.mentornet.model;

import jakarta.persistence.*;

@Entity @Table(name="mentorship_mappings", uniqueConstraints=@UniqueConstraint(name="uk_mentor_student",columnNames={"mentor_id","student_id"}))
public class MentorshipMapping {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="mentor_id",nullable=false) private User mentor;
    @ManyToOne(optional=false) @JoinColumn(name="student_id",nullable=false) private User student;
    protected MentorshipMapping() {}
    public MentorshipMapping(User mentor,User student){this.mentor=mentor;this.student=student;}
    public Long getId(){return id;} public User getMentor(){return mentor;} public User getStudent(){return student;}
}
