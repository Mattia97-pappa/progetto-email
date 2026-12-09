package com.xmail.campaign_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.objenesis.instantiator.annotations.Typology;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "advertising_campaign")
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "advertising_id")
    private Integer id;

    @Column(name = "advertising_uuid", nullable = false, unique = true)
    private UUID campaignUuid;

    @ManyToOne
    @JoinColumn(name = "advertising_campaign_type")
    private AdvertisingTypology typology;

    @Column(name = "advertising_campaign_name", length = 150)
    private String name;

    @Column(name = "advertising_campaign_desc")
    private String description;

    @Column(name = "advertising_campaign_start")
    private LocalDate startDate;

    @Column(name = "advertising_campaign_end")
    private LocalDate endDate;

    @Column(name = "advertising_campaign_active")
    private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "advertising_campaign_status", nullable = false)
    private CampaignStateEnum campaignStateEnum;


    @Column(name = "advertising_campaign_sent_at")
    private LocalDateTime sentDate;


}
