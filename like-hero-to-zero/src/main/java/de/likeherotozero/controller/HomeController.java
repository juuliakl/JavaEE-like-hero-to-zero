package de.likeherotozero.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import de.likeherotozero.service.EmissionService;

@Controller
public class HomeController {
    private final EmissionService emissionService;

    public HomeController(EmissionService emissionService) {
        this.emissionService = emissionService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "") String search,
            Model model) {

        model.addAttribute(
                "emissions",
                emissionService.getLatestEmissions(search));

        model.addAttribute("searchTerm", search);

        return "index";
    }
    
}
