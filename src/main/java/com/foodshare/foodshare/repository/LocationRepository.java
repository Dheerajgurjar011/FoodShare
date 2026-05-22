package com.foodshare.foodshare.repository;

import com.foodshare.foodshare.model.User;
import com.foodshare.foodshare.model.VolunteerLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<VolunteerLocation, Long> {

    // get location using full User object
    Optional<VolunteerLocation> findByVolunteer(User volunteer);

    // get location using volunteer id (more commonly used)
    Optional<VolunteerLocation> findByVolunteerId(Long volunteerId);
}