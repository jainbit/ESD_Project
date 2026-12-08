package com.esd.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "course_schedule",
       uniqueConstraints = @UniqueConstraint(name = "uq_room_day_time_slot", columnNames = {"day", "time", "room", "building"}))
public class CourseSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "time", nullable = false, length = 30)
    private String time;

    @Enumerated(EnumType.STRING)
    @Column(name = "day", nullable = false, length = 15)
    private DayOfWeekSlot day;

    @Column(name = "room", nullable = false, length = 40)
    private String room;

    @Column(name = "building", nullable = false, length = 80)
    private String building;

    public CourseSchedule() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public DayOfWeekSlot getDay() { return day; }
    public void setDay(DayOfWeekSlot day) { this.day = day; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
}
