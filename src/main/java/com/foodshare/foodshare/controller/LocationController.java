package com.foodshare.foodshare.controller;

import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.enums.UserRole;
import com.foodshare.foodshare.model.VolunteerLocation;
import com.foodshare.foodshare.service.LocationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/location")
public class LocationController {

    @Autowired
    private LocationService locationService;

    // ================= UPDATE LOCATION =================
    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<?> updateLocation(@RequestParam Double latitude,
                                            @RequestParam Double longitude,
                                            HttpSession session) {

        User user = (User) session.getAttribute("user");

        // ✅ ENUM FIX
        if (user == null || user.getRole() != UserRole.VOLUNTEER) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        try {
            VolunteerLocation location =
                    locationService.updateLocation(user.getId(), latitude, longitude);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("latitude", location.getLatitude());
            response.put("longitude", location.getLongitude());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Error updating location: " + e.getMessage());
        }
    }

    // ================= DEACTIVATE LOCATION =================
    @PostMapping("/deactivate")
    @ResponseBody
    public ResponseEntity<?> deactivateLocation(HttpSession session) {

        User user = (User) session.getAttribute("user");

        // ✅ ENUM FIX (THIS WAS YOUR ERROR)
        if (user == null || user.getRole() != UserRole.VOLUNTEER) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        try {
            locationService.deactivateLocation(user.getId());
            return ResponseEntity.ok("Location deactivated");

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Error deactivating location");
        }
    }

    // ================= GET LOCATION =================
    @GetMapping("/get/{volunteerId}")
    @ResponseBody
    public ResponseEntity<?> getLocation(@PathVariable Long volunteerId,
                                         HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        Optional<VolunteerLocation> locationOpt =
                locationService.getLocationByVolunteerId(volunteerId);

        if (locationOpt.isPresent() && locationOpt.get().isActive()) {
            return ResponseEntity.ok(locationOpt.get());
        }

        return ResponseEntity.notFound().build();
    }

    // ================= TRACK PAGE =================
    @GetMapping("/track/{volunteerId}")
    public String trackVolunteerPage(@PathVariable Long volunteerId,
                                     Model model,
                                     HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("volunteerId", volunteerId);

        return "trackVolunteer";
    }
}