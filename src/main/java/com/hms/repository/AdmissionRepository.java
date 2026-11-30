package com.hms.repository;
import com.hms.entity.Admission;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AdmissionRepository extends JpaRepository<Admission, Integer> {

    @org.springframework.data.jpa.repository.Query("select count(r) from Admission r where r.patient_id = :patientId")
    long countForPatient(@org.springframework.data.repository.query.Param("patientId") Integer patientId);
}
