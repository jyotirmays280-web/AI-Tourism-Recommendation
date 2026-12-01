package com.example.aitourism.repository;

import com.example.aitourism.entity.SourceRegister;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SourceRegisterRepository extends JpaRepository<SourceRegister, Long> {

    Optional<SourceRegister> findBySourceNameIgnoreCase(String sourceName);

    List<SourceRegister> findBySourceTypeIgnoreCase(String sourceType);

    List<SourceRegister> findByIsMockTrue();
}