package de.likeherotozero.service;

import java.util.List;
import java.util.Optional;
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
}
