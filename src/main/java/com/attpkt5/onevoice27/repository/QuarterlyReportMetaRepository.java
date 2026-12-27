package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.QuarterlyReportMeta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface QuarterlyReportMetaRepository extends JpaRepository<QuarterlyReportMeta, Long> {
    Optional<QuarterlyReportMeta> findByYearAndQuarter(int year, int quarter);
}
