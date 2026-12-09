package com.xmail.campaign_service.repository;


import com.xmail.campaign_service.entity.Campaign;
import com.xmail.campaign_service.entity.CampaignStateEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;


@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Integer> {

    Optional<Campaign> findByCampaignUuid(UUID campaignUuid);

    @Modifying
    @Query("""
        UPDATE Campaign c
        SET c.campaignStateEnum = :newStatus
        WHERE c.campaignUuid = :campaignUuid
          AND c.campaignStateEnum = :expectedStatus
        """)
    int updateStatus(@Param("campaignUuid") UUID campaignUuid,
                     @Param("expectedStatus") CampaignStateEnum expectedStatus,
                     @Param("newStatus") CampaignStateEnum newStatus);

}
