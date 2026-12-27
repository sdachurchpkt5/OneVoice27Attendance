package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.SabbathClass;
import com.attpkt5.onevoice27.model.WeeklyClassStat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WeeklyClassStatRepository extends JpaRepository<WeeklyClassStat, Long> {
    Optional<WeeklyClassStat> findBySabbathClassAndYearAndQuarterAndSabbathNum(SabbathClass sabbathClass, int year, int quarter, int sabbathNum);
    List<WeeklyClassStat> findByYearAndQuarter(int year, int quarter);
}
