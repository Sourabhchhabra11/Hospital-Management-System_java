package com.hms.repository;
import com.hms.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {
    @org.springframework.data.jpa.repository.Query("select p from Prescription p order by p.patient_id, p.pres_id")
    java.util.List<Prescription> ordered();
    @org.springframework.data.jpa.repository.Query("select count(r) from Prescription r where r.patient_id = :patientId")
    long countForPatient(@org.springframework.data.repository.query.Param("patientId") Integer patientId);
}
