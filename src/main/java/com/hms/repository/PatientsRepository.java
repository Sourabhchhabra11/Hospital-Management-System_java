package com.hms.repository;
import com.hms.entity.Patients;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PatientsRepository extends JpaRepository<Patients, Integer> {
    java.util.List<Patients> findByEmail(String email);
}
