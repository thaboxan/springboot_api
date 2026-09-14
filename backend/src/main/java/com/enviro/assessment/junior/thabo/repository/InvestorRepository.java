package com.enviro.assessment.junior.thabo.repository;

import com.enviro.assessment.junior.thabo.entity.Investor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestorRepository extends JpaRepository<Investor, Long> {
}
