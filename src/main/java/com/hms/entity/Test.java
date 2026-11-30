package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "test")
public class Test {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "name", nullable = false, length = 20)
    private String name;
    @Column(name = "email", nullable = false, length = 20)
    private String email;
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public void setId(Integer value) { this.id = value; }
    public void setName(String value) { this.name = value; }
    public void setEmail(String value) { this.email = value; }
}
