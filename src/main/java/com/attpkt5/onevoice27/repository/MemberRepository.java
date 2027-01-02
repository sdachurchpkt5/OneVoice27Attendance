package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.Member;
import com.attpkt5.onevoice27.model.SabbathClass;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    @EntityGraph(attributePaths = {"sabbathClass"})
    List<Member> findBySabbathClassOrderByListOrderAsc(SabbathClass sabbathClass);

    @EntityGraph(attributePaths = {"sabbathClass"})
    List<Member> findBySabbathClassAndStatusOrderByListOrderAsc(SabbathClass sabbathClass, String status);

    long countByStatus(String status);
}
