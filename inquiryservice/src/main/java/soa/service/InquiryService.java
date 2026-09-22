package soa.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import jakarta.servlet.http.HttpServletRequest;

import soa.model.Inquiry;
import soa.repo.InquiryRepo;

@Service
public class InquiryService {

    private final InquiryRepo inquiryRepo;
    private final RestClient restClient;
    private final HttpServletRequest request;

    public InquiryService(
            InquiryRepo inquiryRepo,
            RestClient restClient,
            HttpServletRequest request) {

        this.inquiryRepo = inquiryRepo;
        this.restClient = restClient;
        this.request = request;
    }

    public Inquiry addInquiry(Inquiry inquiry) {

        String propertyUrl =
                "http://localhost:8081/properties/"
                + inquiry.getPropertyId();

        try {

            String authorization =
                    request.getHeader("Authorization");

            System.out.println(
                    "Calling Property Service: " + propertyUrl);

            System.out.println(
                    "Authorization present: "
                    + (authorization != null));

            PropertyResponse property =
                    restClient.get()
                            .uri(propertyUrl)
                            .header("Authorization", authorization)
                            .retrieve()
                            .body(PropertyResponse.class);

            System.out.println(
                    "Property response: " + property);

            if (property == null) {
                return null;
            }

            if (!"AVAILABLE".equalsIgnoreCase(property.status())) {

                System.out.println(
                        "Property is not AVAILABLE");

                return null;
            }

        } catch (Exception e) {

            System.out.println(
                    "ERROR CALLING PROPERTY SERVICE:");

            e.printStackTrace();

            return null;
        }

        if (inquiry.getStatus() == null
                || inquiry.getStatus().isEmpty()) {

            inquiry.setStatus("OPEN");
        }

        inquiry.setCreatedAt(LocalDateTime.now());

        return inquiryRepo.save(inquiry);
    }

    public List<Inquiry> getAllInquiries() {
        return inquiryRepo.findAll();
    }

    public Inquiry getInquiryById(Long id) {
        return inquiryRepo.findById(id).orElse(null);
    }

    public Inquiry updateInquiry(Long id, Inquiry inquiry) {

        Inquiry existingInquiry =
                inquiryRepo.findById(id).orElse(null);

        if (existingInquiry != null) {

            existingInquiry.setUserId(
                    inquiry.getUserId());

            existingInquiry.setPropertyId(
                    inquiry.getPropertyId());

            existingInquiry.setMessage(
                    inquiry.getMessage());

            existingInquiry.setStatus(
                    inquiry.getStatus());

            return inquiryRepo.save(existingInquiry);
        }

        return null;
    }

    public void deleteInquiry(Long id) {
        inquiryRepo.deleteById(id);
    }

    public record PropertyResponse(
            Long propertyId,
            String title,
            String propertyType,
            String status) {
    }
}