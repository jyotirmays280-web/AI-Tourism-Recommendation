package com.example.aitourism.repository;
import com.example.aitourism.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    Optional<Destination> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}