package com.example.aitourism.repository;
import com.example.aitourism.entity.Attraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {

    List<Attraction> findByDestinationId(Long destinationId);

    List<Attraction> findByDestinationIdAndCategoryIgnoreCase(Long destinationId, String category);

    @Query("""
            SELECT a FROM Attraction a
            WHERE a.destinationId = :destinationId
              AND (:category IS NULL OR LOWER(a.category) = LOWER(:category))
              AND (:interest IS NULL OR :interest MEMBER OF a.interestTags)
              AND (:accessibleOnly = FALSE OR a.accessibilityNotes IS NOT NULL)
            """)
    List<Attraction> search(@Param("destinationId") Long destinationId,
                            @Param("category") String category,
                            @Param("interest") String interest,
                            @Param("accessibleOnly") boolean accessibleOnly);

    List<Attraction> findByDestinationIdAndFamilyFriendlyTrue(Long destinationId);
}
