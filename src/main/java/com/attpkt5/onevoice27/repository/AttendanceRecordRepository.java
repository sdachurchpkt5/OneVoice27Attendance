package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.AttendanceRecord;
import com.attpkt5.onevoice27.model.Member;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByMemberAndYearAndQuarterAndSabbathNum(Member member, int year, int quarter, int sabbathNum);
    Optional<AttendanceRecord> findByMemberIdAndYearAndQuarterAndSabbathNum(Long memberId, int year, int quarter, int sabbathNum);

    @EntityGraph(attributePaths = {"member", "member.sabbathClass"})
    List<AttendanceRecord> findByYearAndQuarter(int year, int quarter);

    @EntityGraph(attributePaths = {"member", "member.sabbathClass"})
    List<AttendanceRecord> findByYearAndQuarterAndSabbathNum(int year, int quarter, int sabbathNum);
}
