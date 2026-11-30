package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "trigr")
public class Trigr {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tid")
    private Integer tid;
    @Column(name = "pid", nullable = false)
    private Integer pid;
    @Column(name = "email", nullable = false, length = 50)
    private String email;
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    @Column(name = "action", nullable = false, length = 50)
    private String action;
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    public Integer getTid() { return tid; }
    public Integer getPid() { return pid; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getAction() { return action; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTid(Integer value) { this.tid = value; }
    public void setPid(Integer value) { this.pid = value; }
    public void setEmail(String value) { this.email = value; }
    public void setName(String value) { this.name = value; }
    public void setAction(String value) { this.action = value; }
    public void setTimestamp(LocalDateTime value) { this.timestamp = value; }
}
