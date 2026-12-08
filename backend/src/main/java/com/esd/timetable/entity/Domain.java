package com.esd.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "domains")
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Long domainId;

    @Column(name = "program", nullable = false, length = 100)
    private String program;

    @Column(name = "batch", nullable = false, length = 50)
    private String batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification", nullable = false, length = 100)
    private String qualification;

    public Domain() {}

    public Long getDomainId() { return domainId; }
    public void setDomainId(Long domainId) { this.domainId = domainId; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
