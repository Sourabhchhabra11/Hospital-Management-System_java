package com.hms.repository;
import com.hms.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BedRepository extends JpaRepository<Bed, Integer> {
    @org.springframework.data.jpa.repository.Query("select b from Bed b where b.is_occupied = false")
    java.util.List<Bed> available();
}
