package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.AttendanceRecord;
import com.attpkt5.onevoice27.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByMemberAndYearAndQuarterAndSabbathNum(Member member, int year, int quarter, int sabbathNum);
    List<AttendanceRecord> findByYearAndQuarter(int year, int quarter);
}
