
package com.erp.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.erp.academic.entity.Hostel;

@Repository
public interface HostelRepository extends JpaRepository<Hostel, Long> {

    List<Hostel> findByStudentIsNull();

    List<Hostel> findByStudentIsNotNull();

    List<Hostel> findByFloor(Integer floor);

    List<Hostel> findByFloorAndStudentIsNull(Integer floor);

    boolean existsByStudentStudentId(Long studentId);

    boolean existsByStudentStudentIdAndIdNot(Long studentId, Long roomId);
}
