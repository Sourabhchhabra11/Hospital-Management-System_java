package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "doctors")
public class Doctors {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "did")
    private Integer did;
    @Column(name = "email", nullable = false, length = 50)
    private String email;
    @Column(name = "doctorname", nullable = false, length = 50)
    private String doctorname;
    @Column(name = "dept", nullable = false, length = 100)
    private String dept;
    public Integer getDid() { return did; }
    public String getEmail() { return email; }
    public String getDoctorname() { return doctorname; }
    public String getDept() { return dept; }
    public void setDid(Integer value) { this.did = value; }
    public void setEmail(String value) { this.email = value; }
    public void setDoctorname(String value) { this.doctorname = value; }
    public void setDept(String value) { this.dept = value; }
}
