package soa.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Property;

public interface PropertyRepo extends JpaRepository<Property, Long> {

}