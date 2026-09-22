package soa.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpServletRequest;

import soa.model.Visit;
import soa.repo.VisitRepo;

@Service
public class VisitService {

    private final VisitRepo visitRepo;
    private final RestClient restClient;
    private final HttpServletRequest request;

    public VisitService(
            VisitRepo visitRepo,
            RestClient restClient,
            HttpServletRequest request) {

        this.visitRepo = visitRepo;
        this.restClient = restClient;
        this.request = request;
    }

    // Add a new visit
    public Visit addVisit(Visit visit) {

        // Check for duplicate scheduled visit
        boolean alreadyScheduled =
                visitRepo.existsByPropertyIdAndUserIdAndVisitDateAndStatus(
                        visit.getPropertyId(),
                        visit.getUserId(),
                        visit.getVisitDate(),
                        "SCHEDULED");

        if (alreadyScheduled) {
            throw new IllegalArgumentException(
                    "A visit is already scheduled for this property, user and date");
        }

        // Property Service URL
        String propertyUrl =
                "http://localhost:8081/properties/"
                + visit.getPropertyId();

        PropertyResponse property;

        try {

            // Get JWT from current request
            String authorization =
                    request.getHeader("Authorization");

            System.out.println(
                    "Authorization header present: "
                    + (authorization != null));

            // Call Property Service and forward JWT
            property = restClient.get()
                    .uri(propertyUrl)
                    .header("Authorization", authorization)
                    .retrieve()
                    .body(PropertyResponse.class);

            System.out.println(
                    "Property Service response received");

        } catch (Exception e) {

            System.out.println(
                    "========== PROPERTY SERVICE ERROR ==========");

            System.out.println(
                    "Property ID: "
                    + visit.getPropertyId());

            System.out.println(
                    "Exception type: "
                    + e.getClass().getName());

            System.out.println(
                    "Exception message: "
                    + e.getMessage());

            e.printStackTrace();

            System.out.println(
                    "============================================");

            return null;
        }

        // Property response is empty
        if (property == null) {

            System.out.println(
                    "Property Service returned null");

            return null;
        }

        // Show property status
        System.out.println(
                "Property status received: "
                + property.status());

        // Property must be available for scheduling
        if (!"AVAILABLE".equalsIgnoreCase(
                property.status())) {

            System.out.println(
                    "Property is not available for visit.");

            return null;
        }

        // Default status
        if (visit.getStatus() == null
                || visit.getStatus().isEmpty()) {

            visit.setStatus("SCHEDULED");
        }

        // Save visit to PostgreSQL
        return visitRepo.save(visit);
    }

    // Get all visits
    public List<Visit> getAllVisits() {
        return visitRepo.findAll();
    }

    // Get visit by ID
    public Visit getVisitById(Long id) {
        return visitRepo.findById(id).orElse(null);
    }

    // Update visit
    public Visit updateVisit(Long id, Visit visit) {

        Visit existingVisit =
                visitRepo.findById(id).orElse(null);

        if (existingVisit != null) {

            existingVisit.setPropertyId(
                    visit.getPropertyId());

            existingVisit.setUserId(
                    visit.getUserId());

            existingVisit.setVisitDate(
                    visit.getVisitDate());

            existingVisit.setStatus(
                    visit.getStatus());

            return visitRepo.save(existingVisit);
        }

        return null;
    }

    // Cancel a scheduled visit
    public Visit cancelVisit(Long id) {

        Visit existingVisit =
                visitRepo.findById(id).orElse(null);

        if (existingVisit == null) {
            return null;
        }

        if (!"SCHEDULED".equalsIgnoreCase(
                existingVisit.getStatus())) {

            return null;
        }

        existingVisit.setStatus("CANCELLED");

        return visitRepo.save(existingVisit);
    }

    // Delete visit
    public void deleteVisit(Long id) {
        visitRepo.deleteById(id);
    }

    // Receives property information from Property Service
    public record PropertyResponse(
            Long propertyId,
            String title,
            String propertyType,
            String status) {
    }
}