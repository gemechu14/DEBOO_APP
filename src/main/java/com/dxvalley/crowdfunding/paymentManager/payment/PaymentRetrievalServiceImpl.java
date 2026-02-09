package com.dxvalley.crowdfunding.paymentManager.payment;

import com.dxvalley.crowdfunding.exception.customException.ResourceNotFoundException;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentMapper;
import com.dxvalley.crowdfunding.paymentManager.paymentDTO.PaymentResponse;
import com.dxvalley.crowdfunding.utils.CurrentLoggedInUser;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentRetrievalServiceImpl implements PaymentRetrievalService {
    private final PaymentRepository paymentRepository;
    private final CurrentLoggedInUser currentLoggedInUser;

    public List<PaymentResponse> getPaymentByCampaignId(Long campaignId) {
        List<Payment> payments = this.paymentRepository
                .findByCampaignIdAndPaymentStatusOrderByAmountDescPayerFullName(campaignId, PaymentStatus.SUCCESS);

        return payments.stream().map(PaymentMapper::toPaymentResponse).toList();
    }

//        List<PaymentResponse> consolidatedPayments = payments.stream()
//                .collect(Collectors.groupingBy(
//                        payment -> {
//                            List<Object> key = Arrays.asList(
//                                    payment.getCampaign().getId(),
//                                    payment.getCurrency(),
//                                    payment.getPaymentContactInfo(),
//                                    payment.getPaymentAccount(),
//                                    payment.getIsAnonymous(),
//                                    payment.getPaymentStatus(),
//                                    payment.getPaymentProcessor()
//                            );
//
//                            // If any element in the key is null, treat the payment individually
//                            if (key.contains(null)) {
//                                return Collections.singletonList(payment);
//                            } else {
//                                return key;
//                            }
//                        },
//                        Collectors.summingDouble(Payment::getAmount)
//                ))
//                .entrySet()
//                .stream()
//                .map(entry -> {
////                    List<Object> key = (List<Object>) entry.getKey();
////                    Double totalAmount = entry.getValue();
//
//                    Object[] keyArray = entry.getKey().toArray();
//                    List<Object> key = Arrays.asList(keyArray);
//                    Double totalAmount = entry.getValue();
//
//                    // Use the key to extract the latest payment information
//                    Payment latestPayment = payments.stream()
//                            .filter(payment -> key.equals(Arrays.asList(
//                                    payment.getId(),
//                                    payment.getPaymentAccount(),
//                                    payment.getIsAnonymous(),
//                                    payment.getPaymentStatus(),
//                                    payment.getPaymentProcessor(),
//                                    payment.getCampaign().getId()
//                            )))
//                            .max(Comparator.comparing(Payment::getTransactionOrderedDate))
//                            .orElseThrow();
//
//                    // Create a new Payment with the aggregated amount and latest payment information
//                    return getPay(latestPayment, totalAmount);
//                })
//                .sorted(Comparator.comparingDouble(PaymentResponse::getAmount).reversed())
//                .toList();


    private PaymentResponse getPay(Payment payment, Double totalAmount) {
        PaymentResponse paymentResponse = new PaymentResponse();
        paymentResponse.setAmount(payment.getAmount());
        paymentResponse.setCurrency(payment.getCurrency());
        paymentResponse.setPaymentStatus(payment.getPaymentStatus());

        String payerFullName = payment.getIsAnonymous() ? "Anonymous" : payment.getPayerFullName();
        if (payerFullName != null)
            paymentResponse.setPayerFullName(payerFullName.toUpperCase());
        else
            paymentResponse.setPayerFullName("Anonymous");

        paymentResponse.setTransactionCompletedDate(payment.getTransactionCompletedDate());
        paymentResponse.setPaymentProcessor(payment.getPaymentProcessor());
        paymentResponse.setCampaignId(payment.getCampaign().getId());
        paymentResponse.setCampaignTitle(payment.getCampaign().getTitle());
        return paymentResponse;
    }


    @Override
    public List<PaymentResponse> myPayments() {
        String username = currentLoggedInUser.getUserName();

        List<Payment> payments = paymentRepository.findByUserUsernameAndPaymentStatus(username, PaymentStatus.SUCCESS);
        if (payments.isEmpty())
            throw new ResourceNotFoundException("You have not made any contributions yet.");

        return payments.stream().map(PaymentMapper::toPaymentResponse).toList();
    }
    public PaymentRetrievalServiceImpl(PaymentRepository paymentRepository, CurrentLoggedInUser currentLoggedInUser) {
        this.paymentRepository = paymentRepository;
        this.currentLoggedInUser = currentLoggedInUser;
    }
}
