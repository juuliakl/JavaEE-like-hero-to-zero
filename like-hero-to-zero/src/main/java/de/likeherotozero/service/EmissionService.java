package de.likeherotozero.service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRecordRepository;
import de.likeherotozero.model.Country;
import de.likeherotozero.model.EmissionRecord;

@Service
public class EmissionService {

    private final CountryRepository countryRepository;
    private final EmissionRecordRepository emissionRecordRepository;
    
    public EmissionService(CountryRepository countryRepository, EmissionRecordRepository emissionRecordRepository) {
        this.countryRepository = countryRepository;
        this.emissionRecordRepository = emissionRecordRepository;
    }

    public List<Country> getAllCountries() {
        return countryRepository.findAllByOrderByNameAsc();
    }

    public Optional<EmissionRecord> getLatestEmissionForCountry(Country country) {
        return emissionRecordRepository.findFirstByCountryOrderByReportingYearDesc(country);
    }

    public List<Country> searchCountries(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) {
            return getAllCountries();
        }

        String cleanedSearchTerm = searchTerm.trim();

        Optional<Country> countryByCode = countryRepository.findByCodeIgnoreCase(cleanedSearchTerm);

        if (countryByCode.isPresent()) {
            return List.of(countryByCode.get());
        }

        return countryRepository.findByNameContainingIgnoreCaseOrderByNameAsc(cleanedSearchTerm);
    }

    public List<EmissionRecord> getLatestEmissions(String searchTerm) {
        List<EmissionRecord> latestEmissions = new ArrayList<>();

        for (Country country : searchCountries(searchTerm)) {
            getLatestEmissionForCountry(country)
                .ifPresent(latestEmissions::add);
        }

        return latestEmissions;
    }

    public List<EmissionRecord> getAllEmissions() {
        return emissionRecordRepository.findAllByOrderByCountry_NameAscReportingYearDesc();
    }

    public EmissionRecord createEmission(
        Long countryId,
        Integer reportingYear,
        BigDecimal emissionKt,
        String source) {

    if (countryId == null) {
        throw new IllegalArgumentException("Bitte ein Land auswählen.");
    }

    if (reportingYear == null) {
        throw new IllegalArgumentException("Bitte ein Berichtsjahr angeben.");
    }

    if (emissionKt == null || emissionKt.signum() < 0) {
        throw new IllegalArgumentException("Der Emissionswert muss mindestens 0 sein.");
    }

    if (source == null || source.isBlank()) {
        throw new IllegalArgumentException("Bitte eine Quelle angeben.");
    }

    Country country = countryRepository.findById(countryId)
            .orElseThrow(() -> new IllegalArgumentException("Das Land wurde nicht gefunden."));

    if (emissionRecordRepository.existsByCountryAndReportingYear(country, reportingYear)) {
        throw new IllegalArgumentException("Für dieses Land und Jahr existiert bereits ein Emissionswert.");
    }

    EmissionRecord emissionRecord = new EmissionRecord(country, reportingYear, emissionKt, source.trim());
        return emissionRecordRepository.save(emissionRecord);
    }

    public void deleteEmission(Long emissionId) {
        if (emissionId == null || !emissionRecordRepository.existsById(emissionId)) {
            throw new IllegalArgumentException("Der Emissionswert wurde nicht gefunden.");
        }
        emissionRecordRepository.deleteById(emissionId);
    }

    public EmissionRecord getEmissionById(Long emissionId) {
        if (emissionId == null) {
            throw new IllegalArgumentException("Der Emissionswert wurde nicht gefunden");
        }
        return emissionRecordRepository.findById(emissionId).orElseThrow(() -> new IllegalArgumentException("Der Emissionswert wurde nicht gefunden."));
    }

    public EmissionRecord updateEmission(Long emissionId, Long countryId, Integer reportingYear, BigDecimal emissionKt, String source) {

    EmissionRecord emissionRecord = getEmissionById(emissionId);

    if (countryId == null) {
        throw new IllegalArgumentException("Bitte ein Land auswählen.");
    }

    if (reportingYear == null) {
        throw new IllegalArgumentException("Bitte ein Berichtsjahr angeben.");
    }

    if (emissionKt == null || emissionKt.signum() < 0) {
        throw new IllegalArgumentException("Der Emissionswert muss mindestens 0 sein.");
    }

    if (source == null || source.isBlank()) {
        throw new IllegalArgumentException("Bitte eine Quelle angeben.");
    }

    Country country = countryRepository.findById(countryId).orElseThrow(() -> new IllegalArgumentException("Das Land wurde nicht gefunden."));

    if (emissionRecordRepository.existsByCountryAndReportingYearAndIdNot(country, reportingYear, emissionId)) {
        throw new IllegalArgumentException("Für dieses Land und Jahr existiert bereits ein Emissionswert.");
    }

    emissionRecord.setCountry(country);
    emissionRecord.setReportingYear(reportingYear);
    emissionRecord.setEmissionKt(emissionKt);
    emissionRecord.setSource(source.trim());

    return emissionRecordRepository.save(emissionRecord);
}
}
