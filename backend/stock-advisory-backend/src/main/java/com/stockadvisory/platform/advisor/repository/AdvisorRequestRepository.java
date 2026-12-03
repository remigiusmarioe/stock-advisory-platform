package com.stockadvisory.platform.advisor.repository;

import com.stockadvisory.platform.advisor.entity.AdvisorRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdvisorRequestRepository extends JpaRepository<AdvisorRequest, Long> {

List<AdvisorRequest> findByAdvisorEmail(String email);

}
