package soa.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import soa.model.Property;
import soa.repo.PropertyRepo;

@Service
public class PropertyService {

    private final PropertyRepo propertyRepo;

    public PropertyService(PropertyRepo propertyRepo) {
        this.propertyRepo = propertyRepo;
    }

    // CREATE
    public Property addProperty(Property property) {

        property.setCreatedAt(LocalDateTime.now());

        if (property.getStatus() == null || property.getStatus().isEmpty()) {
            property.setStatus("AVAILABLE");
        }

        return propertyRepo.save(property);
    }

    // READ ALL
    public List<Property> getAllProperties() {
        return propertyRepo.findAll();
    }

    // READ BY ID
    public Property getPropertyById(Long id) {
        return propertyRepo.findById(id).orElse(null);
    }

    // UPDATE
    public Property updateProperty(Long id, Property property) {

        Property existingProperty = propertyRepo.findById(id).orElse(null);

        if (existingProperty != null) {

            existingProperty.setTitle(property.getTitle());
            existingProperty.setPropertyType(property.getPropertyType());
            existingProperty.setListingType(property.getListingType());

            existingProperty.setAddress(property.getAddress());
            existingProperty.setCity(property.getCity());
            existingProperty.setState(property.getState());
            existingProperty.setPincode(property.getPincode());

            existingProperty.setPrice(property.getPrice());
            existingProperty.setAreaSqft(property.getAreaSqft());

            existingProperty.setBedrooms(property.getBedrooms());
            existingProperty.setBathrooms(property.getBathrooms());

            existingProperty.setDescription(property.getDescription());
            existingProperty.setStatus(property.getStatus());
            existingProperty.setAgentId(property.getAgentId());

            return propertyRepo.save(existingProperty);
        }

        return null;
    }

    // DELETE
    public void deleteProperty(Long id) {
        propertyRepo.deleteById(id);
    }
}