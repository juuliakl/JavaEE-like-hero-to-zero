package de.likeherotozero.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import de.likeherotozero.model.Country;
import de.likeherotozero.model.EmissionRecord;
import de.likeherotozero.repository.CountryRepository;
import de.likeherotozero.repository.EmissionRecordRepository;

@Component
public class DataInitializer implements CommandLineRunner{

    private final CountryRepository countryRepository;
    private final EmissionRecordRepository emissionRecordRepository;
    
    public DataInitializer(CountryRepository countryRepository, EmissionRecordRepository emissionRecordRepository) {
        this.countryRepository = countryRepository;
        this.emissionRecordRepository = emissionRecordRepository;
    }

    @Override
    public void run(String... args) {
        if (countryRepository.count() > 0) {
            return;
        }

                addCountryWithEmissions(
                "AUT", "Österreich",
                "62.6472", "58.4761", "58.0304");

        addCountryWithEmissions(
                "CHE", "Schweiz",
                "34.4805", "33.6661", "33.7321");

        addCountryWithEmissions(
                "DEU", "Deutschland",
                "658.0886", "589.6596", "579.9356");

        addCountryWithEmissions(
                "ESP", "Spanien",
                "238.6544", "220.9934", "220.0839");

        addCountryWithEmissions(
                "FRA", "Frankreich",
                "307.6802", "284.1541", "274.4505");

        addCountryWithEmissions(
                "GBR", "Vereinigtes Königreich",
                "324.9949", "304.7866", "292.4194");

        addCountryWithEmissions(
                "ITA", "Italien",
                "331.006", "304.3081", "299.2285");

        addCountryWithEmissions(
                "NLD", "Niederlande",
                "133.114", "122.9178", "118.7909");

        addCountryWithEmissions(
                "POL", "Polen",
                "307.9616", "280.6501", "276.0619");

        addCountryWithEmissions(
                "USA", "Vereinigte Staaten",
                "4815.7665", "4618.2675", "4632.1649");
    }

    private void addCountryWithEmissions(String code, String name, String value2022Mt, String value2023Mt, String value2024Mt) {
        Country country = countryRepository.save(
                new Country(code, name));

        BigDecimal conversionFactor = BigDecimal.valueOf(1000);
        String source =
                "World Bank Open Data, EN.GHG.CO2.MT.CE.AR5";

        emissionRecordRepository.saveAll(List.of(
                new EmissionRecord(
                        country,
                        2022,
                        new BigDecimal(value2022Mt)
                                .multiply(conversionFactor),
                        source),
                new EmissionRecord(
                        country,
                        2023,
                        new BigDecimal(value2023Mt)
                                .multiply(conversionFactor),
                        source),
                new EmissionRecord(
                        country,
                        2024,
                        new BigDecimal(value2024Mt)
                                .multiply(conversionFactor),
                        source)
        ));
    }
}
