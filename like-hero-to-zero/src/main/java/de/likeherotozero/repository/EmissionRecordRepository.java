package de.likeherotozero.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import de.likeherotozero.model.Country;
import de.likeherotozero.model.EmissionRecord;

public interface EmissionRecordRepository extends JpaRepository<EmissionRecord, Long> {
    
    Optional<EmissionRecord> findFirstByCountryOrderByReportingYearDesc(Country country);

    boolean existsByCountryAndReportingYear(Country country, Integer reportingYear);

    List<EmissionRecord> findAllByOrderByCountry_NameAscReportingYearDesc();

    boolean existsByCountryAndReportingYearAndIdNot(Country country, Integer reportingYear, Long id);
}
