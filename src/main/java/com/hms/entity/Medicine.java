package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "medicine")
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "med_id")
    private Integer med_id;
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    @Column(name = "category", nullable = false, length = 100)
    private String category;
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 0;
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unit_price;
    @Column(name = "reorder_level", nullable = false)
    private Integer reorder_level = 10;
    public Integer getMed_id() { return med_id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnit_price() { return unit_price; }
    public Integer getReorder_level() { return reorder_level; }
    public void setMed_id(Integer value) { this.med_id = value; }
    public void setName(String value) { this.name = value; }
    public void setCategory(String value) { this.category = value; }
    public void setQuantity(Integer value) { this.quantity = value; }
    public void setUnit_price(BigDecimal value) { this.unit_price = value; }
    public void setReorder_level(Integer value) { this.reorder_level = value; }
}
