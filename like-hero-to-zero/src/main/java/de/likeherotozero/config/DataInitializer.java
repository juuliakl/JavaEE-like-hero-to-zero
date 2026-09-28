package de.likeherotozero.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import de.likeherotozero.model.Country;
import de.likeherotozero.model.EmissionRecord;
import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRecordRepository;
import jakarta.transaction.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final BigDecimal MT_TO_KT = BigDecimal.valueOf(1000);

    private static final String SOURCE = "World Bank Open Data, EN.GHG.CO2.MT.CE.AR5";

    private final CountryRepository countryRepository;
    private final EmissionRecordRepository emissionRecordRepository;
    
    public DataInitializer(CountryRepository countryRepository, EmissionRecordRepository emissionRecordRepository) {
        this.countryRepository = countryRepository;
        this.emissionRecordRepository = emissionRecordRepository;
    }

    @Override
    @Transactional 
    public void run(String... args) throws IOException {
        
        if (countryRepository.findByCodeIgnoreCase("ABW").isPresent()) {
            return;
        }

        Map<String, String> countries = loadCountries();

        int importedCountries = 0;
        int importedEmissions = 0;

        ClassPathResource emissionsResource = new ClassPathResource("data/emissions.csv");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(emissionsResource.getInputStream(), StandardCharsets.UTF_8))) {
            skipPreamble(reader);

            CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setAllowMissingColumnNames(true)
                .get();
            
            try (CSVParser parser = format.parse(reader)) {
                for (CSVRecord record : parser) {
                    String countryCode = record.get("Country Code").trim();
                    String countryName = countries.get(countryCode);

                    if (countryName == null) {
                        continue;
                    }

                    Optional<Country> existingCountry = countryRepository.findByCodeIgnoreCase(countryCode);
                    Country country;

                    if (existingCountry.isPresent()) {
                        country = existingCountry.get();
                    } else {
                        country = countryRepository.save(new Country(countryCode, countryName));

                        importedCountries++;
                    }

                    importedEmissions += importYear(record, country, 2022);

                    importedEmissions += importYear(record, country, 2023);

                    importedEmissions += importYear(record, country, 2024);
                }
            }
        }

        System.out.println("CSV-Import abgeschlossen: " + importedCountries + " Länder und " + importedEmissions + " Emissionswerte hinzugefügt.");

    }

    private Map<String, String> loadCountries() throws IOException {
        Map<String, String> countries = new LinkedHashMap<>();

        ClassPathResource countriesResource = new ClassPathResource("data/countries.csv");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(countriesResource.getInputStream(), StandardCharsets.UTF_8))) {
            removeByteOrderMark(reader);

            CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setAllowMissingColumnNames(true)
                .get();
            
            try (CSVParser parser = format.parse(reader)) {
                for (CSVRecord record : parser) {
                    String region = record.get("Region").trim();

                    if (!region.isBlank()) {
                        String code = record.get("Country Code").trim();

                        String name = record.get("TableName").trim();

                        countries.put(code, name);
                    }
                }
            }
        }

        return countries;
    }

    private int importYear(CSVRecord record, Country country, int reportingYear) {
        String valueMt = record.get(String.valueOf(reportingYear)).trim();

        if (valueMt.isBlank()) {
            return 0;
        }

        if (emissionRecordRepository.existsByCountryAndReportingYear(country, reportingYear)) {
            return 0;
        }

        BigDecimal emissionKt = new BigDecimal(valueMt).multiply(MT_TO_KT);

        emissionRecordRepository.save(new EmissionRecord(country, reportingYear, emissionKt, SOURCE));

        return 1;
    }

    private void skipPreamble(BufferedReader reader) throws IOException {
        for (int line = 0; line < 4; line++) {
            if (reader.readLine() == null) {
                throw new IOException("Die Emissionsdatei besitzt keinen gültigen Tabellenkopf");
            }
        }
    }

    private void removeByteOrderMark(BufferedReader reader) throws IOException {
        reader.mark(1);

        if (reader.read() != '\uFEFF') {
            reader.reset();
        }
    }
}   