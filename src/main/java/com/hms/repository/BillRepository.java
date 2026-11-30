package com.hms.repository;
import com.hms.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BillRepository extends JpaRepository<Bill, Integer> {

    @org.springframework.data.jpa.repository.Query("select count(r) from Bill r where r.patient_id = :patientId")
    long countForPatient(@org.springframework.data.repository.query.Param("patientId") Integer patientId);
}
