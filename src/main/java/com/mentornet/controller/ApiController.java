package com.mentornet.controller;

import com.mentornet.model.*; import com.mentornet.service.MentorNetService; import org.springframework.format.annotation.DateTimeFormat; import org.springframework.web.bind.annotation.*;
import java.time.*; import java.util.*;

@RestController @RequestMapping("/api") @CrossOrigin
public class ApiController {
    private final MentorNetService service;
    public ApiController(MentorNetService service){this.service=service;}
    public record LoginRequest(String email,String password,Role role){}
    public record RegisterRequest(String name,String email,String password,Role role,String department){}
    public record SessionRequest(Long studentId,Long mentorId,@DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime sessionDate,String agenda){}
    public record ActionRequest(Long actorId,String action,@DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime sessionDate,String feedback){}
    public record GoalRequest(Long studentId,String title,@DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate targetDate){}
    public record GoalUpdate(Long actorId,Boolean completed){}
    @PostMapping("/auth/register") public Map<String,Object> register(@RequestBody RegisterRequest r){return userView(service.register(r.name(),r.email(),r.password(),r.role(),r.department()));}
    @PostMapping("/auth/login") public Map<String,Object> login(@RequestBody LoginRequest request){User u=service.login(request.email(),request.password(),request.role());return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole(),"department",u.getDepartment());}
    @GetMapping("/users") public List<Map<String,Object>> users(){return service.allUsers().stream().map(this::userView).toList();}
    @GetMapping("/mentors") public List<Map<String,Object>> mentors(){return service.mentors().stream().map(this::userView).toList();}
    @GetMapping("/dashboard/{userId}") public Map<String,Object> dashboard(@PathVariable long userId){Map<String,Object> raw=service.dashboard(userId);Map<String,Object> out=new LinkedHashMap<>();out.put("user",userView((User)raw.get("user")));for(String k:List.of("upcoming","completedGoals","pending"))if(raw.containsKey(k))out.put(k,raw.get(k));if(raw.containsKey("sessions"))out.put("sessions",((List<MentoringSession>)raw.get("sessions")).stream().map(this::sessionView).toList());if(raw.containsKey("goals"))out.put("goals",((List<Goal>)raw.get("goals")).stream().map(this::goalView).toList());if(raw.containsKey("mentees"))out.put("mentees",((List<User>)raw.get("mentees")).stream().map(this::userView).toList());if(raw.containsKey("users"))out.put("users",((List<User>)raw.get("users")).stream().map(this::userView).toList());return out;}
    @GetMapping("/students/{id}/goals") public List<Map<String,Object>> goals(@PathVariable long id){return service.goals(id).stream().map(this::goalView).toList();}
    @PostMapping("/sessions") public Map<String,Object> book(@RequestBody SessionRequest r){return sessionView(service.book(r.studentId(),r.mentorId(),r.sessionDate(),r.agenda()));}
    @PatchMapping("/sessions/{id}") public Map<String,Object> action(@PathVariable long id,@RequestBody ActionRequest r){return sessionView(service.act(id,r.actorId(),r.action(),r.sessionDate(),r.feedback()));}
    @PostMapping("/goals") public Map<String,Object> addGoal(@RequestBody GoalRequest r){return goalView(service.addGoal(r.studentId(),r.title(),r.targetDate()));}
    @PatchMapping("/goals/{id}") public Map<String,Object> updateGoal(@PathVariable long id,@RequestBody GoalUpdate r){return goalView(service.goalStatus(id,r.actorId(),Boolean.TRUE.equals(r.completed())));}
    @GetMapping("/mentors/{id}/mentees") public List<Map<String,Object>> mentees(@PathVariable long id){return service.mentees(id).stream().map(this::userView).toList();}
    private Map<String,Object> userView(User u){return Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole(),"department",u.getDepartment());}
    private Map<String,Object> sessionView(MentoringSession s){Map<String,Object> m=new LinkedHashMap<>();m.put("id",s.getId());m.put("mentor",userView(s.getMentor()));m.put("student",userView(s.getStudent()));m.put("sessionDate",s.getSessionDate());m.put("agenda",s.getAgenda());m.put("status",s.getStatus());m.put("feedback",s.getFeedback());return m;}
    private Map<String,Object> goalView(Goal g){return Map.of("id",g.getId(),"studentId",g.getStudent().getId(),"title",g.getGoalTitle(),"targetDate",g.getTargetDate(),"status",g.getStatus());}
}
