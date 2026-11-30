package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "bill")
public class Bill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bill_id")
    private Integer bill_id;
    @Column(name = "patient_id", nullable = false)
    private Integer patient_id;
    @Column(name = "consult_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal consult_fee = BigDecimal.ZERO;
    @Column(name = "bed_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal bed_charge = BigDecimal.ZERO;
    @Column(name = "med_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal med_charge = BigDecimal.ZERO;
    @Column(name = "lab_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal lab_charge = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patients patient;
    public Integer getBill_id() { return bill_id; }
    public Integer getPatient_id() { return patient_id; }
    public BigDecimal getConsult_fee() { return consult_fee; }
    public BigDecimal getBed_charge() { return bed_charge; }
    public BigDecimal getMed_charge() { return med_charge; }
    public BigDecimal getLab_charge() { return lab_charge; }
    public Patients getPatient() { return patient; }
    // Match Python's floating-point property; do not write the generated SQL total column.
    public double getTotal() {
        return value(consult_fee) + value(bed_charge) + value(med_charge) + value(lab_charge);
    }
    private double value(BigDecimal amount) { return amount == null ? 0 : amount.doubleValue(); }
    public void setBill_id(Integer value) { this.bill_id = value; }
    public void setPatient_id(Integer value) { this.patient_id = value; }
    public void setConsult_fee(BigDecimal value) { this.consult_fee = value; }
    public void setBed_charge(BigDecimal value) { this.bed_charge = value; }
    public void setMed_charge(BigDecimal value) { this.med_charge = value; }
    public void setLab_charge(BigDecimal value) { this.lab_charge = value; }
    public void setPatient(Patients value) { this.patient = value; }
}
