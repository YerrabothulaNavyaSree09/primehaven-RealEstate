package soa.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import soa.model.Visit;
import soa.service.VisitService;

@RestController
public class VisitController {

    private final VisitService visitService;

    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    // Add a new visit
    @PostMapping("/visits")
    public ResponseEntity<?> addVisit(@RequestBody Visit visit) {

        Visit savedVisit = visitService.addVisit(visit);

        if (savedVisit == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Property does not exist or is not available for visit");
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedVisit);
    }

    // Get all visits
    @GetMapping("/visits")
    public List<Visit> getAllVisits() {
        return visitService.getAllVisits();
    }

    // Get visit by ID
    @GetMapping("/visits/{id}")
    public Visit getVisitById(@PathVariable Long id) {
        return visitService.getVisitById(id);
    }

    // Update visit
    @PutMapping("/visits/{id}")
    public Visit updateVisit(
            @PathVariable Long id,
            @RequestBody Visit visit) {

        return visitService.updateVisit(id, visit);
    }

    // Cancel a scheduled visit
    @PutMapping("/visits/{id}/cancel")
    public ResponseEntity<?> cancelVisit(@PathVariable Long id) {

        Visit cancelledVisit = visitService.cancelVisit(id);

        if (cancelledVisit == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Visit does not exist or is already cancelled");
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(cancelledVisit);
    }

    // Delete visit
    @DeleteMapping("/visits/{id}")
    public String deleteVisit(@PathVariable Long id) {

        visitService.deleteVisit(id);

        return "Visit deleted successfully";
    }

    // Handle duplicate visit requests
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(
            IllegalArgumentException e) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }
}