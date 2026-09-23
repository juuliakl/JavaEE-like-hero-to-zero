package de.likeherotozero.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import de.likeherotozero.service.EmissionService;

@Controller
public class AdminController {

    private final EmissionService emissionService;

    public AdminController(EmissionService emissionService) {
        this.emissionService = emissionService;
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("emissions", emissionService.getAllEmissions());
        return "admin";
    }
    
    @GetMapping("/admin/emissions/new")
    public String newEmissionForm(Model model) {
        model.addAttribute("countries", emissionService.getAllCountries());

        return "emission-form";
    }

    @PostMapping("/admin/emissions")
    public String createEmission(
            @RequestParam Long countryId,
            @RequestParam Integer reportingYear,
            @RequestParam BigDecimal emissionKt,
            @RequestParam String source,
            Model model) {
        try {emissionService.createEmission(countryId, reportingYear, emissionKt, source);
            return "redirect:/admin?created";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            model.addAttribute("countries", emissionService.getAllCountries());

            model.addAttribute("selectedCountryId", countryId);
            model.addAttribute("reportingYear", reportingYear);
            model.addAttribute("emissionKt", emissionKt);
            model.addAttribute("source", source);

        return "emission-form";
        }
    }
}
