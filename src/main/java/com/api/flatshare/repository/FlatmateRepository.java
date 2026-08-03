package com.api.flatshare.repository;

import com.api.flatshare.model.Flatmate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface FlatmateRepository extends JpaRepository<Flatmate, Long> {
    boolean existsByName (String name);
    Optional<Flatmate> findByName (String name);
    boolean existsBySecondaryId (Long secondaryId);
    Optional<Flatmate> findBySecondaryId (Long secondaryId);
}
