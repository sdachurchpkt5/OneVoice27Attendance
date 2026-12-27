package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.PerbaktianRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PerbaktianRecordRepository extends JpaRepository<PerbaktianRecord, Long> {
    Optional<PerbaktianRecord> findByYearAndQuarterAndSabbathNum(int year, int quarter, int sabbathNum);
    List<PerbaktianRecord> findByYearAndQuarter(int year, int quarter);
}
