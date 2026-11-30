package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "user")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "username", nullable = false, length = 50)
    private String username;
    @Column(name = "usertype", nullable = false, length = 50)
    private String usertype;
    @Column(name = "email", nullable = false, length = 50, unique = true)
    private String email;
    @Column(name = "password", nullable = false, length = 1000)
    private String password;
    public Integer getId() { return id; }
    public String getUsername() { return username; }
    public String getUsertype() { return usertype; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setId(Integer value) { this.id = value; }
    public void setUsername(String value) { this.username = value; }
    public void setUsertype(String value) { this.usertype = value; }
    public void setEmail(String value) { this.email = value; }
    public void setPassword(String value) { this.password = value; }
}
