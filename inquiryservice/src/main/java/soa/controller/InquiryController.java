package soa.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import soa.model.Inquiry;
import soa.service.InquiryService;

@RestController
public class InquiryController {

    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    // Add a new inquiry
    @PostMapping("/inquiries")
    public ResponseEntity<?> addInquiry(
            @RequestBody Inquiry inquiry) {

        Inquiry savedInquiry =
                inquiryService.addInquiry(inquiry);

        if (savedInquiry == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Property does not exist or is not available for inquiry");
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedInquiry);
    }

    // Get all inquiries
    @GetMapping("/inquiries")
    public List<Inquiry> getAllInquiries() {
        return inquiryService.getAllInquiries();
    }

    // Get inquiry by ID
    @GetMapping("/inquiries/{id}")
    public ResponseEntity<?> getInquiryById(
            @PathVariable Long id) {

        Inquiry inquiry =
                inquiryService.getInquiryById(id);

        if (inquiry == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Inquiry not found");
        }

        return ResponseEntity.ok(inquiry);
    }

    // Update inquiry
    @PutMapping("/inquiries/{id}")
    public ResponseEntity<?> updateInquiry(
            @PathVariable Long id,
            @RequestBody Inquiry inquiry) {

        Inquiry updatedInquiry =
                inquiryService.updateInquiry(id, inquiry);

        if (updatedInquiry == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Inquiry not found");
        }

        return ResponseEntity.ok(updatedInquiry);
    }

    // Delete inquiry
    @DeleteMapping("/inquiries/{id}")
    public ResponseEntity<String> deleteInquiry(
            @PathVariable Long id) {

        Inquiry existingInquiry =
                inquiryService.getInquiryById(id);

        if (existingInquiry == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Inquiry not found");
        }

        inquiryService.deleteInquiry(id);

        return ResponseEntity.ok(
                "Inquiry deleted successfully");
    }
}