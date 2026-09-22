package soa.repo;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Visit;

public interface VisitRepo extends JpaRepository<Visit, Long> {

    boolean existsByPropertyIdAndUserIdAndVisitDateAndStatus(
            Long propertyId,
            Long userId,
            LocalDate visitDate,
            String status);
}