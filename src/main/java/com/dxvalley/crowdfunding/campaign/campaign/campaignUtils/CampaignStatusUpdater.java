package com.dxvalley.crowdfunding.campaign.campaign.campaignUtils;

import com.dxvalley.crowdfunding.campaign.campaign.Campaign;
import com.dxvalley.crowdfunding.campaign.campaign.CampaignRepository;
import com.dxvalley.crowdfunding.campaign.campaign.CampaignStage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.List;


@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class CampaignStatusUpdater {
    private final CampaignRepository campaignRepository;
    private final DateTimeFormatter dateTimeFormatter;

    @Scheduled(
            fixedDelay = 300000L
    )
    @Async("asyncExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateCampaignStatus() {
        List<Campaign> campaigns = this.campaignRepository.findByCampaignStage(CampaignStage.FUNDING);
        LocalDateTime currentDateTime = LocalDateTime.now();
        Iterator iterator = campaigns.iterator();

        while(iterator.hasNext()) {
            Campaign campaign = (Campaign)iterator.next();
            String completedAt = campaign.getCompletedAt();
            if (completedAt != null && !completedAt.isEmpty()) {
                try {
                    LocalDateTime expiredAt = LocalDateTime.parse(completedAt, this.dateTimeFormatter);
                    if (expiredAt.isBefore(currentDateTime)) {
                        campaign.setCampaignStage(CampaignStage.COMPLETED);
                    }
                } catch (Exception e) {
                    // Log parsing errors but continue processing other campaigns
                    log.error("Error parsing completedAt for campaign ID {}: {}", campaign.getId(), e.getMessage(), e);
                }
            }
        }

        this.campaignRepository.saveAll(campaigns);
    }
}
