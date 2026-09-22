package soa.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import soa.model.Inquiry;

public interface InquiryRepo extends JpaRepository<Inquiry, Long> {

}