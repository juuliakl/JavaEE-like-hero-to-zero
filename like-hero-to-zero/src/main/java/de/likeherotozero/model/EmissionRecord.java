package de.likeherotozero.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

import jakarta.persistence.Column;

@Entity
@Table(
    name = "emission_record",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_emission_country_year",
            columnNames = {"country_id", "reporting_year"}
        )
    }
)

public class EmissionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @Column(name = "reporting_year", nullable = false)
    private Integer reportingYear;

    @Column(name = "emission_kt", nullable = false, precision = 15, scale = 3)
    private BigDecimal emissionKt;

    @Column(nullable = false, length = 255)
    private String source;

    protected EmissionRecord() {
    }

    public EmissionRecord(Country country, Integer reportingYear, BigDecimal emissionKt, String source) {
        this.country = country;
        this.reportingYear = reportingYear;
        this.emissionKt = emissionKt;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Integer getReportingYear() {
        return reportingYear;
    }

    public void setReportingYear(Integer reportingYear) {
        this.reportingYear = reportingYear;
    }

    public BigDecimal getEmissionKt() {
        return emissionKt;
    }

    public void setEmissionKt(BigDecimal emissionKt) {
        this.emissionKt = emissionKt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}


