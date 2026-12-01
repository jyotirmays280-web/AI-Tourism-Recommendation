package com.example.aitourism.repository;
import com.example.aitourism.entity.FaqEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqEntryRepository extends JpaRepository<FaqEntry, Long> {

    List<FaqEntry> findByDestinationId(Long destinationId);
}
