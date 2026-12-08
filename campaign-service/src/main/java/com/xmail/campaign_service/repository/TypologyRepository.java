package com.xmail.campaign_service.repository;

import com.xmail.campaign_service.entity.AdvertisingTypology;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TypologyRepository extends JpaRepository<AdvertisingTypology, Long> {

    Optional<AdvertisingTypology> findByTypologyName(String typologyName);

}
