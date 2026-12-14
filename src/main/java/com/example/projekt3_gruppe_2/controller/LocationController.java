package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Location;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.LocationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LocationController {
    private final LocationService locationService;
    private final AuthenticationService auth;

    public LocationController(LocationService locationService, AuthenticationService auth) {
        this.locationService = locationService;
        this.auth = auth;
    }

    @GetMapping("/locations")
    public String showLocations(Model model, HttpSession session) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("locations", locationService.getAll());
        auth.buildNav(session, model);
        return "locationList";
    }

    @GetMapping("/admin/createLocation")
    public String createLocationForm(Model model, HttpSession session) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("location", new Location());
        auth.buildNav(session, model);
        return "admin/createLocation";
    }

    @PostMapping("/admin/createLocation")
    public String createLocation(@ModelAttribute("location") Location location,
                                 @RequestParam(value = "locationType", required = false) String locationType,
                                 Model model, HttpSession session) {
        if (!auth.isAdmin(session)) {
            return "redirect:/dashboard";
        }
        if (location.getPostalCode() < 0 || location.getPostalCode() > 9999
                || isBlank(location.getTownName())
                || isBlank(location.getStreetName())
                || isBlank(location.getStreetNumber())
                || (locationType != null && !locationType.isBlank()
                && !"DS".equals(locationType) && !"FDM".equals(locationType))) {
            model.addAttribute("locationType", locationType);
            model.addAttribute("error", "Enter a town, a four-digit postal code, a street, and a street number.");
            auth.buildNav(session, model);
            return "admin/createLocation";
        }

        location.setDS("DS".equals(locationType));
        location.setFDM("FDM".equals(locationType));
        try {
            locationService.createLocation(location);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            model.addAttribute("locationType", locationType);
            model.addAttribute("error", exception.getMessage());
            auth.buildNav(session, model);
            return "admin/createLocation";
        }
        return "redirect:/locations";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
