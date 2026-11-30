package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "patients")
public class Patients {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pid")
    private Integer pid;
    @Column(name = "email", nullable = false, length = 50)
    private String email;
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    @Column(name = "gender", nullable = false, length = 50)
    private String gender;
    @Column(name = "slot", nullable = false, length = 50)
    private String slot;
    @Column(name = "disease", nullable = false, length = 50)
    private String disease;
    @Column(name = "dept", nullable = false, length = 50)
    private String dept;
    @Column(name = "number", nullable = false, length = 12)
    private String number;
    @Column(name = "time", nullable = false)
    private LocalTime time;
    @Column(name = "date", nullable = false)
    private LocalDate date;
    public Integer getPid() { return pid; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getSlot() { return slot; }
    public String getDisease() { return disease; }
    public String getDept() { return dept; }
    public String getNumber() { return number; }
    public LocalTime getTime() { return time; }
    public LocalDate getDate() { return date; }
    public void setPid(Integer value) { this.pid = value; }
    public void setEmail(String value) { this.email = value; }
    public void setName(String value) { this.name = value; }
    public void setGender(String value) { this.gender = value; }
    public void setSlot(String value) { this.slot = value; }
    public void setDisease(String value) { this.disease = value; }
    public void setDept(String value) { this.dept = value; }
    public void setNumber(String value) { this.number = value; }
    public void setTime(LocalTime value) { this.time = value; }
    public void setDate(LocalDate value) { this.date = value; }
}
