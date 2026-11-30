package com.hms.entity;
import jakarta.persistence.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name = "lab_report")
public class LabReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Integer report_id;
    @Column(name = "patient_id", nullable = false)
    private Integer patient_id;
    @Column(name = "test_id", nullable = false)
    private Integer test_id;
    @Column(name = "result", nullable = false, columnDefinition = "TEXT")
    private String result;
    @Column(name = "report_date", nullable = false)
    private LocalDate report_date;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patients patient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", insertable = false, updatable = false)
    private LabTest lab_test;
    public Integer getReport_id() { return report_id; }
    public Integer getPatient_id() { return patient_id; }
    public Integer getTest_id() { return test_id; }
    public String getResult() { return result; }
    public LocalDate getReport_date() { return report_date; }
    public Patients getPatient() { return patient; }
    public LabTest getLab_test() { return lab_test; }
    public void setReport_id(Integer value) { this.report_id = value; }
    public void setPatient_id(Integer value) { this.patient_id = value; }
    public void setTest_id(Integer value) { this.test_id = value; }
    public void setResult(String value) { this.result = value; }
    public void setReport_date(LocalDate value) { this.report_date = value; }
    public void setPatient(Patients value) { this.patient = value; }
    public void setLab_test(LabTest value) { this.lab_test = value; }
}
