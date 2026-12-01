package com.example.aitourism.repository;

import com.example.aitourism.entity.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterestRepository extends JpaRepository<Interest, Long> {

    List<Interest> findByDestinationIgnoreCase(String destination);

    List<Interest> findByCategoryIgnoreCase(String category);
}