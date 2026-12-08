package com.esd.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "specialisation_course",
       uniqueConstraints = @UniqueConstraint(name = "uq_specialisation_course", columnNames = {"specialisation_id", "course_id"}))
public class SpecialisationCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "specialisation_id", nullable = false)
    private Specialisation specialisation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public SpecialisationCourse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Specialisation getSpecialisation() { return specialisation; }
    public void setSpecialisation(Specialisation specialisation) { this.specialisation = specialisation; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
