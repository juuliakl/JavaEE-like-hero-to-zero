package de.likeherotozero.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import de.likeherotozero.model.Country;

public interface CountryRepository extends JpaRepository<Country, Long> {
    List<Country> findAllByOrderByNameAsc();

    Optional<Country> findByCodeIgnoreCase(String code);

    List<Country> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
