package com.dxvalley.crowdfunding.admin.statistics;

import com.dxvalley.crowdfunding.campaign.campaign.Campaign;
import com.dxvalley.crowdfunding.campaign.campaign.CampaignRepository;
import com.dxvalley.crowdfunding.campaign.campaign.CampaignStage;
import com.dxvalley.crowdfunding.paymentManager.payment.Payment;
import com.dxvalley.crowdfunding.paymentManager.payment.PaymentRepository;
import com.dxvalley.crowdfunding.paymentManager.payment.PaymentStatus;
import com.dxvalley.crowdfunding.paymentManager.paymentGateway.PaymentProcessor;
import com.dxvalley.crowdfunding.userManager.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StatisticsService {
    private static final double BIRR_PER_DOLLAR = 54.0;

    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public StatisticsData getStatistics() {
        StatisticsData dashBoardResponse = new StatisticsData();
        dashBoardResponse.setUserStatistics(getUserStatistics());
        dashBoardResponse.setCampaignStatistics(getCampaignStatistics());
        dashBoardResponse.setPaymentStatistics(getPaymentStatistics());
        return dashBoardResponse;
    }

    private UserStatistics getUserStatistics() {
        UserStatistics userResponse = new UserStatistics();
        userResponse.setTotalUsers((int) this.userRepository.count());
        return userResponse;
    }

    private CampaignStatistics getCampaignStatistics() {
        List<Campaign> campaigns = this.campaignRepository.findAll().stream()
                .filter(campaign -> campaign.getCampaignStage() != CampaignStage.INITIAL)
                .toList();

        CampaignStatistics campResponse = new CampaignStatistics();
        campResponse.setTotalCampaigns(campaigns.size());
        campResponse.setTotalActiveCampaigns((int) campaigns.stream()
                .filter(campaign -> campaign.getCampaignStage() == CampaignStage.FUNDING)
                .count());
        campResponse.setRewardsCampaigns(countByFundingType(campaigns, "REWARD"));
        campResponse.setEquityCampaigns(countByFundingType(campaigns, "EQUITY"));
        campResponse.setDonationCampaigns(countByFundingType(campaigns, "DONATION"));
        return campResponse;
    }

    // Only successful payments are real money collected; pending/failed/on-hold attempts are ignored
    private PaymentStatistics getPaymentStatistics() {
        List<Payment> payments = this.paymentRepository.findAll().stream()
                .filter(payment -> payment.getPaymentStatus() == PaymentStatus.SUCCESS)
                .toList();

        double birr = 0.0;
        double dollar = 0.0;
        for (Payment payment : payments) {
            if (isDollar(payment))
                dollar += payment.getAmount();
            else
                birr += payment.getAmount();
        }
        double totalAmountCollected = birr + dollar * BIRR_PER_DOLLAR;

        List<PaymentProcessorStatistics> paymentProcessorResponses = new ArrayList<>();
        for (PaymentProcessor processor : PaymentProcessor.values()) {
            List<Payment> processorPayments = payments.stream()
                    .filter(payment -> payment.getPaymentProcessor() == processor)
                    .toList();
            double amountCollected = processorPayments.stream().mapToDouble(this::amountInBirr).sum();
            paymentProcessorResponses.add(this.paymentProcessorResponse(processor.toString(),
                    processorPayments.size(), amountCollected, payments.size(), totalAmountCollected));
        }

        PaymentStatistics paymentResponse = new PaymentStatistics();
        paymentResponse.setPaymentProcessors(paymentProcessorResponses);
        paymentResponse.setTotalAmountCollectedOnPlatFormInBirr(totalAmountCollected);
        paymentResponse.setTotalCollectedInDollar(dollar);
        paymentResponse.setTotalCollectedInBirr(birr);
        return paymentResponse;
    }

    // Payments without a currency are treated as ETB, the platform's default currency
    private boolean isDollar(Payment payment) {
        return "USD".equalsIgnoreCase(payment.getCurrency());
    }

    private double amountInBirr(Payment payment) {
        return isDollar(payment) ? payment.getAmount() * BIRR_PER_DOLLAR : payment.getAmount();
    }

    // Null-safe and case-insensitive: old campaigns may have no funding type or a differently cased name
    private int countByFundingType(List<Campaign> campaigns, String name) {
        return (int) campaigns.stream()
                .filter(campaign -> campaign.getFundingType() != null
                        && name.equalsIgnoreCase(campaign.getFundingType().getName()))
                .count();
    }

    private PaymentProcessorStatistics paymentProcessorResponse(String name, int usageCount, double amountCollected,
                                                                int totalTimesUsed, double totalAmountCollected) {
        PaymentProcessorStatistics paymentProcessorResponse = new PaymentProcessorStatistics();
        paymentProcessorResponse.setName(name);
        paymentProcessorResponse.setUsageCount(usageCount);
        paymentProcessorResponse.setAmountCollected(amountCollected);
        paymentProcessorResponse.setUsagePercentage(percentage(usageCount, totalTimesUsed));
        paymentProcessorResponse.setAmountCollectedPercentage(percentage(amountCollected, totalAmountCollected));
        return paymentProcessorResponse;
    }

    private String percentage(double part, double total) {
        return String.format("%.2f", total == 0 ? 0.0 : part / total * 100.0);
    }

    public StatisticsService(final CampaignRepository campaignRepository, final UserRepository userRepository, final PaymentRepository paymentRepository) {
        this.campaignRepository = campaignRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }
}
