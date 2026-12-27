package com.attpkt5.onevoice27.repository;

import com.attpkt5.onevoice27.model.SabbathClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SabbathClassRepository extends JpaRepository<SabbathClass, Long> {
    Optional<SabbathClass> findByName(String name);
}
