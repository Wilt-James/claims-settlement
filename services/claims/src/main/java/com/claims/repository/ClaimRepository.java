package com.claims.repository;

import com.claims.domain.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, UUID> {
    
    List<Claim> findByPolicyNoOrderByCreatedAtDesc(String policyNo);
    
    List<Claim> findByStatusOrderByCreatedAtDesc(Claim.ClaimStatus status);
    
    @Query("SELECT c FROM Claim c WHERE c.policyNo = :policyNo AND c.status IN :statuses")
    List<Claim> findByPolicyNoAndStatusIn(@Param("policyNo") String policyNo, 
                                         @Param("statuses") List<Claim.ClaimStatus> statuses);
}