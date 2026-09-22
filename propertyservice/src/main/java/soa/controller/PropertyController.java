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

import soa.model.Property;
import soa.service.PropertyService;

@RestController
public class PropertyController {

    private final PropertyService propertyService;

    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    // Add property
    @PostMapping("/properties")
    public Property addProperty(@RequestBody Property property) {
        return propertyService.addProperty(property);
    }

    // Get all properties
    @GetMapping("/properties")
    public List<Property> getAllProperties() {
        return propertyService.getAllProperties();
    }

    // Get property by ID
    @GetMapping("/properties/{id}")
    public ResponseEntity<?> getPropertyById(@PathVariable Long id) {

        Property property = propertyService.getPropertyById(id);

        if (property == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Property not found");
        }

        return ResponseEntity.ok(property);
    }

    // Update property
    @PutMapping("/properties/{id}")
    public ResponseEntity<?> updateProperty(
            @PathVariable Long id,
            @RequestBody Property property) {

        Property updatedProperty =
                propertyService.updateProperty(id, property);

        if (updatedProperty == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Property not found");
        }

        return ResponseEntity.ok(updatedProperty);
    }

    // Delete property
    @DeleteMapping("/properties/{id}")
    public ResponseEntity<String> deleteProperty(@PathVariable Long id) {

        Property property = propertyService.getPropertyById(id);

        if (property == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("Property not found");
        }

        propertyService.deleteProperty(id);

        return ResponseEntity.ok("Property deleted successfully");
    }
}