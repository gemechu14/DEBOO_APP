package com.dxvalley.crowdfunding.tokenManager;

import com.dxvalley.crowdfunding.exception.customException.BadRequestException;
import com.dxvalley.crowdfunding.exception.customException.ResourceNotFoundException;
import com.dxvalley.crowdfunding.messageManager.email.EmailBuilder;
import com.dxvalley.crowdfunding.messageManager.email.EmailService;
import com.dxvalley.crowdfunding.messageManager.sms.SmsService;
import com.dxvalley.crowdfunding.userManager.user.UserUtils;
import com.dxvalley.crowdfunding.userManager.user.Users;
import com.dxvalley.crowdfunding.utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConfirmationTokenServiceImpl implements ConfirmationTokenService {
    private final ConfirmationTokenRepository confirmationTokenRepository;
    private final EmailService emailService;
    private final EmailBuilder emailBuilder;
    private final UserUtils userUtils;
    private final SmsService smsService;
    private final DateTimeFormatter dateTimeFormatter;

    public ConfirmationToken getToken(String token) {
        return (ConfirmationToken)confirmationTokenRepository.findByToken(token).orElseThrow(() -> {
            return new ResourceNotFoundException("Invalid Token");
        });
    }

    public void sendConfirmationToken(String contact) {
        Users user = userUtils.utilGetUserByUsername(contact);
        if (emailService.isValidEmail(contact)) {
            sendEmailConfirmation(user);
        } else {
            sendOtpConfirmation(user);
        }

    }

    public void sendConfirmationToken(Users user) {
        String username = user.getUsername();
        if (emailService.isValidEmail(username)) {
            sendEmailConfirmation(user);
        } else {
            sendOtpConfirmation(user);
        }

    }

    private void sendEmailConfirmation(Users user) {
        String token = UUID.randomUUID().toString();
        String link = "https://debo.coopbankoromiasc.com/verify/" + token;
        String username = user.getUsername();
        emailService.send(username, EmailBuilder.emailBuilderForUserConfirmation(user.getFullName(), link), "Confirm your email");
        saveConfirmationToken(user, token, 30);
    }

    private void sendOtpConfirmation(Users user) {
        String token = String.format("%06d", (new Random()).nextInt(999999));
        smsService.sendOtp(user.getUsername(), token);
        saveConfirmationToken(user, token, 3);
    }

    @Transactional(rollbackFor = {Exception.class})
    public ResponseEntity<ApiResponse> confirmToken(String token) {
        ConfirmationToken confirmationToken = checkTokenExpiration(token);
        String username = confirmationToken.getUser().getUsername();
        Users user = userUtils.utilGetUserByUsername(username);
        user.setVerified(true);
        user.setEditedAt(LocalDateTime.now().format(dateTimeFormatter));
        userUtils.saveUser(user);
        confirmationTokenRepository.delete(confirmationToken);
        return ApiResponse.success("Confirmed successful.");
    }

    public ConfirmationToken checkTokenExpiration(String token) {
        ConfirmationToken confirmationToken = (ConfirmationToken)confirmationTokenRepository.findByToken(token).orElseThrow(() -> {
            return new BadRequestException("Invalid Token");
        });
        LocalDateTime expiredAt = LocalDateTime.parse(confirmationToken.getExpiresAt(), dateTimeFormatter);
        if (expiredAt.isBefore(LocalDateTime.now())) {
            confirmationTokenRepository.delete(confirmationToken);
            throw new BadRequestException("The token has expired.");
        } else {
            return confirmationToken;
        }
    }

    public ConfirmationToken saveConfirmationToken(Users user, String token, int expirationTimeInMinutes) {
        ConfirmationToken confirmationToken = new ConfirmationToken();
        confirmationToken.setUser(user);
        confirmationToken.setToken(token);
        confirmationToken.setCreatedAt(LocalDateTime.now().format(dateTimeFormatter));
        confirmationToken.setExpiresAt(LocalDateTime.now().plusMinutes((long)expirationTimeInMinutes).format(dateTimeFormatter));
        return (ConfirmationToken)confirmationTokenRepository.save(confirmationToken);
    }
}
