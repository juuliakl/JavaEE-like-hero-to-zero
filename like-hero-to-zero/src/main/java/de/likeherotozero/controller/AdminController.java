package de.likeherotozero.controller;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import de.likeherotozero.model.EmissionRecord;
import de.likeherotozero.service.EmissionService;

@Controller
public class AdminController {

    private final EmissionService emissionService;

    public AdminController(EmissionService emissionService) {
        this.emissionService = emissionService;
    }

    @GetMapping("/admin")
    public String admin(Model model, Authentication authentication) {
        model.addAttribute("emissions", emissionService.getAllEmissions());

        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        model.addAttribute("isAdmin", isAdmin);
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

    @PostMapping ("/admin/emissions/{id}/delete")
    public String deleteEmission(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            emissionService.deleteEmission(id);

            redirectAttributes.addFlashAttribute("successMessage", "Der Emissionswert wurde gelöscht.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping ("/admin/emissions/{id}/edit")
    public String editEmissionForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            EmissionRecord emission = emissionService.getEmissionById(id);
            model.addAttribute("emissionId", emission.getId());
            model.addAttribute("selectedCountryId", emission.getCountry().getId());
            model.addAttribute("reportingYear", emission.getReportingYear());
            model.addAttribute("emissionKt", emission.getEmissionKt());
            model.addAttribute("source", emission.getSource());
            model.addAttribute("countries", emissionService.getAllCountries());

            return "emission-edit-form";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());

            return "redirect:/admin";
        }
    }

    @PostMapping ("/admin/emissions/{id}")
    public String updateEmission(@PathVariable Long id, @RequestParam Long countryId, @RequestParam Integer reportingYear, @RequestParam BigDecimal emissionKt, @RequestParam String source, Model model, RedirectAttributes redirectAttributes) {

        try {
            emissionService.updateEmission(id, countryId, reportingYear, emissionKt, source);

            redirectAttributes.addFlashAttribute("successMessage", "Der Emissionswert wurde aktualisiert.");

            return "redirect:/admin";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());

            model.addAttribute("emissionId", id);
            model.addAttribute("selectedCountryId", countryId);
            model.addAttribute("reportingYear", reportingYear);
            model.addAttribute("emissionKt", emissionKt);
            model.addAttribute("source", source);
            model.addAttribute("countries", emissionService.getAllCountries());

            return "emission-edit-form";
        }
    }
}
