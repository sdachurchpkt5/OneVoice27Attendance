package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.SabbathClass;
import com.attpkt5.onevoice27.model.WeeklyClassStat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WeeklyClassStatRepository extends JpaRepository<WeeklyClassStat, Long> {
    @EntityGraph(attributePaths = {"sabbathClass"})
    Optional<WeeklyClassStat> findBySabbathClassAndYearAndQuarterAndSabbathNum(SabbathClass sabbathClass, int year, int quarter, int sabbathNum);

    @EntityGraph(attributePaths = {"sabbathClass"})
    List<WeeklyClassStat> findByYearAndQuarter(int year, int quarter);
}
