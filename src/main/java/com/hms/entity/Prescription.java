package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "prescription")
public class Prescription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pres_id")
    private Integer pres_id;
    @Column(name = "patient_id", nullable = false)
    private Integer patient_id;
    @Column(name = "doctor_id", nullable = false)
    private Integer doctor_id;
    @Column(name = "med_id", nullable = false)
    private Integer med_id;
    @Column(name = "dosage", nullable = false, length = 100)
    private String dosage;
    @Column(name = "duration", nullable = false, length = 50)
    private String duration;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patients patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", insertable = false, updatable = false)
    private Doctors doctor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "med_id", insertable = false, updatable = false)
    private Medicine medicine;
    public Integer getPres_id() { return pres_id; }
    public Integer getPatient_id() { return patient_id; }
    public Integer getDoctor_id() { return doctor_id; }
    public Integer getMed_id() { return med_id; }
    public String getDosage() { return dosage; }
    public String getDuration() { return duration; }
    public Patients getPatient() { return patient; }
    public Doctors getDoctor() { return doctor; }
    public Medicine getMedicine() { return medicine; }
    public void setPres_id(Integer value) { this.pres_id = value; }
    public void setPatient_id(Integer value) { this.patient_id = value; }
    public void setDoctor_id(Integer value) { this.doctor_id = value; }
    public void setMed_id(Integer value) { this.med_id = value; }
    public void setDosage(String value) { this.dosage = value; }
    public void setDuration(String value) { this.duration = value; }
    public void setPatient(Patients value) { this.patient = value; }
    public void setDoctor(Doctors value) { this.doctor = value; }
    public void setMedicine(Medicine value) { this.medicine = value; }
}
