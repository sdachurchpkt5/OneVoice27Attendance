package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.MembershipMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MembershipMovementRepository extends JpaRepository<MembershipMovement, Long> {
    List<MembershipMovement> findByYearAndQuarter(int year, int quarter);
}
