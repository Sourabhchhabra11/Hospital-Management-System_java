package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "lab_test")
public class LabTest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "test_id")
    private Integer test_id;
    @Column(name = "test_name", nullable = false, length = 100)
    private String test_name;
    @Column(name = "normal_range", nullable = false, length = 100)
    private String normal_range;
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    public Integer getTest_id() { return test_id; }
    public String getTest_name() { return test_name; }
    public String getNormal_range() { return normal_range; }
    public BigDecimal getPrice() { return price; }
    public void setTest_id(Integer value) { this.test_id = value; }
    public void setTest_name(String value) { this.test_name = value; }
    public void setNormal_range(String value) { this.normal_range = value; }
    public void setPrice(BigDecimal value) { this.price = value; }
}
