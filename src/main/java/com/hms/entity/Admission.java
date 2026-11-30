package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "admission")
public class Admission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admission_id")
    private Integer admission_id;
    @Column(name = "patient_id", nullable = false)
    private Integer patient_id;
    @Column(name = "bed_id", nullable = false)
    private Integer bed_id;
    @Column(name = "admit_date", nullable = false)
    private LocalDate admit_date;
    @Column(name = "discharge_date", nullable = true)
    private LocalDate discharge_date;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patients patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bed_id", insertable = false, updatable = false)
    private Bed bed;
    public Integer getAdmission_id() { return admission_id; }
    public Integer getPatient_id() { return patient_id; }
    public Integer getBed_id() { return bed_id; }
    public LocalDate getAdmit_date() { return admit_date; }
    public LocalDate getDischarge_date() { return discharge_date; }
    public Patients getPatient() { return patient; }
    public Bed getBed() { return bed; }
    public void setAdmission_id(Integer value) { this.admission_id = value; }
    public void setPatient_id(Integer value) { this.patient_id = value; }
    public void setBed_id(Integer value) { this.bed_id = value; }
    public void setAdmit_date(LocalDate value) { this.admit_date = value; }
    public void setDischarge_date(LocalDate value) { this.discharge_date = value; }
    public void setPatient(Patients value) { this.patient = value; }
    public void setBed(Bed value) { this.bed = value; }
}
