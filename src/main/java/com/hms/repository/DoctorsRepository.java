package com.hms.repository;
import com.hms.entity.Doctors;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DoctorsRepository extends JpaRepository<Doctors, Integer> {
    java.util.Optional<Doctors> findFirstByDoctorname(String doctorname);
}
