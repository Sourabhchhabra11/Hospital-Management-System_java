package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "bed")
public class Bed {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bed_id")
    private Integer bed_id;
    @Column(name = "ward_name", nullable = false, length = 100)
    private String ward_name;
    @Column(name = "room_no", nullable = false, length = 20)
    private String room_no;
    @Column(name = "bed_type", nullable = false, length = 50)
    private String bed_type;
    @Column(name = "is_occupied", nullable = false)
    private Boolean is_occupied = false;
    public Integer getBed_id() { return bed_id; }
    public String getWard_name() { return ward_name; }
    public String getRoom_no() { return room_no; }
    public String getBed_type() { return bed_type; }
    public Boolean getIs_occupied() { return is_occupied; }
    public void setBed_id(Integer value) { this.bed_id = value; }
    public void setWard_name(String value) { this.ward_name = value; }
    public void setRoom_no(String value) { this.room_no = value; }
    public void setBed_type(String value) { this.bed_type = value; }
    public void setIs_occupied(Boolean value) { this.is_occupied = value; }
}
