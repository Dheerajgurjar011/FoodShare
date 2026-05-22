package com.foodshare.foodshare.service;

import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.model.VolunteerLocation;
import com.foodshare.foodshare.repository.LocationRepository;
import com.foodshare.foodshare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private UserRepository userRepository;

    public VolunteerLocation updateLocation(Long volunteerId, Double latitude, Double longitude) {
        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() -> new RuntimeException("Volunteer not found"));
        
        Optional<VolunteerLocation> existingLocation = locationRepository.findByVolunteer(volunteer);
        VolunteerLocation location;
        
        if (existingLocation.isPresent()) {
            location = existingLocation.get();
            location.setLatitude(latitude);
            location.setLongitude(longitude);
            location.setActive(true);
        } else {
            location = new VolunteerLocation();
            location.setVolunteer(volunteer);
            location.setLatitude(latitude);
            location.setLongitude(longitude);
            location.setActive(true);
        }
        
        return locationRepository.save(location);
    }
    
    public Optional<VolunteerLocation> getLocationByVolunteerId(Long volunteerId) {
        return locationRepository.findByVolunteerId(volunteerId);
    }
    
    public void deactivateLocation(Long volunteerId) {
        Optional<VolunteerLocation> locationOpt = locationRepository.findByVolunteerId(volunteerId);
        if (locationOpt.isPresent()) {
            VolunteerLocation location = locationOpt.get();
            location.setActive(false);
            locationRepository.save(location);
        }
    }
}
