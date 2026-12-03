package com.stockadvisory.platform.advisor.service;


import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.advisor.dto.*;
import com.stockadvisory.platform.advisor.entity.Advisor;
import com.stockadvisory.platform.advisor.entity.AdvisorRequest;
import com.stockadvisory.platform.advisor.repository.AdvisorRepository;
import com.stockadvisory.platform.advisor.repository.AdvisorRequestRepository;
import com.stockadvisory.platform.advisor.repository.PasswordResetTokenRepository;
import com.stockadvisory.platform.advisor.entity.PasswordResetToken;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import java.security.SecureRandom;
import java.util.HexFormat;
import com.stockadvisory.platform.security.JwtService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvisorService {

    private  final AdvisorRepository advisorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private  final AdvisorRequestRepository advisorRequestRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JavaMailSender mailSender;

    public String register(RegisterAdvisorRequest request){
        log.info("Registering advisor with email={}", request.getEmail());
        if(advisorRepository.existsByEmail(request.getEmail())){
            log.info("Advisor registration rejected because email is already registered: {}", request.getEmail());
            return "Email is already Registered.";
        }
        Advisor advisor = Advisor.builder().fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .licenseNo(request.getLicenseNo())
                .firmName(request.getFirmName())
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build();
        advisorRepository.save(advisor);
        log.info("Advisor registered successfully with email={}", request.getEmail());

        return "Advisor Registered Successfully!";
    }

    public String login(LoginAdvisorRequest request){
        log.info("Authenticating advisor with email={}", request.getEmail());
        Advisor advisor = advisorRepository.findByEmail(request.getEmail())
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if(!passwordEncoder.matches(request.getPassword(),advisor.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        log.info("Advisor authenticated successfully for email={}", advisor.getEmail());
        return jwtService.generateToken(advisor.getEmail());
    }


    @Transactional
    public String requestPasswordReset(String email) {
        // Always return the same message to avoid exposing whether an email is registered.
        advisorRepository.findByEmail(email).ifPresent(advisor -> {
            passwordResetTokenRepository.deleteByEmail(email);
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            String token = HexFormat.of().formatHex(bytes);
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .token(token).email(email).expiresAt(LocalDateTime.now().plusMinutes(30)).build();
            passwordResetTokenRepository.save(resetToken);
            String resetUrl = System.getenv().getOrDefault("FRONTEND_URL", "http://localhost:4200")
                    + "/?resetToken=" + token;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Stock Advisory - Password reset");
            message.setText("Use this link to reset your password. It expires in 30 minutes:\n\n" + resetUrl
                    + "\n\nIf you did not request this, ignore this email.");
            mailSender.send(message);
        });
        return "If an account exists for that email, a password reset link has been sent.";
    }

    @Transactional
    public String resetPassword(String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must contain at least 6 characters");
        }
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired reset link"));
        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired reset link");
        }
        Advisor advisor = advisorRepository.findByEmail(resetToken.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid reset request"));
        advisor.setPassword(passwordEncoder.encode(newPassword));
        advisorRepository.save(advisor);
        passwordResetTokenRepository.delete(resetToken);
        return "Password reset successfully. Please sign in.";
    }

    public AdvisorResponse getLoginAdvisor(String email){
        log.info("Loading advisor profile for email={}", email);

                Advisor advisor = advisorRepository.findByEmail(email)
                        .orElseThrow(()-> new RuntimeException("Advisor Not Found!"));
                return new AdvisorResponse(advisor.getAdvisorId(),
                        advisor.getFullName(),
                        advisor.getEmail(),
                        advisor.getLicenseNo(),
                        advisor.getFirmName(),
                        advisor.getStatus(),
                        advisor.getCreatedAt());

    }
    private AdvisorResponse mapToResponse(Advisor advisor) {
        return new AdvisorResponse(
                advisor.getAdvisorId(),
                advisor.getFullName(),
                advisor.getEmail(),
                advisor.getLicenseNo(),
                advisor.getFirmName(),
                advisor.getStatus(),
                advisor.getCreatedAt()
        );
    }

    public AdvisorResponse updateAdvisor(String email, UpdateAdvisorRequest request) {
        log.info("Updating advisor profile for email={}", email);
        Advisor advisor = advisorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Advisor not found"));

        advisor.setFullName(request.getFullName());
        advisor.setLicenseNo(request.getLicenseNo());
        advisor.setFirmName(request.getFirmName());

        advisorRepository.save(advisor);

        return mapToResponse(advisor);
    }

    public String changePassword(String email, ChangePasswordRequest request) {
        log.info("Changing advisor password for email={}", email);
        Advisor advisor = advisorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Advisor not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), advisor.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must contain at least 6 characters");
        }
        advisor.setPassword(passwordEncoder.encode(request.getNewPassword()));
        advisorRepository.save(advisor);

        return "Password changed successfully";
    }

    public String createAdvisorRequest(String email, CreateAdvisorRequest request) {
        log.info("Creating stock recommendation request for email={} symbol={}", email, request.getStockSymbol());

        Advisor advisor = advisorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Advisor not found"));

        AdvisorRequest advisorRequest = new AdvisorRequest();
        advisorRequest.setStockName(request.getStockName());
        advisorRequest.setStockSymbol(request.getStockSymbol());
        advisorRequest.setRecommendation(request.getRecommendation());
        advisorRequest.setTargetPrice(request.getTargetPrice());
        advisorRequest.setReason(request.getReason());
        advisorRequest.setAdvisor(advisor);
        advisorRequest.setCreatedAt(LocalDateTime.now());

        advisorRequestRepository.save(advisorRequest);

        return "Stock recommendation created successfully";
    }
    public List<AdvisorRequestResponse> getMyRequests(String email) {
        log.info("Fetching stock recommendation requests for email={}", email);
        return advisorRequestRepository.findByAdvisorEmail(email)
                .stream()
                .map(r -> new AdvisorRequestResponse(
                        r.getRequestId(),
                        r.getStockName(),
                        r.getStockSymbol(),
                        r.getRecommendation(),
                        r.getTargetPrice(),
                        r.getReason(),
                        r.getCreatedAt()))
                .toList();
    }

    private AdvisorRequestResponse mapToAdvisorRequestResponse(AdvisorRequest request) {
        return new AdvisorRequestResponse(
                request.getRequestId(),
                request.getStockName(),
                request.getStockSymbol(),
                request.getRecommendation(),
                request.getTargetPrice(),
                request.getReason(),
                request.getCreatedAt()
        );
    }

    public AdvisorRequestResponse updateRequest(Long requestId, String email,
                                                UpdateAdvisorRequestDto request) {
        log.info("Updating advisor request id={} for email={}", requestId, email);

        AdvisorRequest advisorRequest = advisorRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!advisorRequest.getAdvisor().getEmail().equals(email)) {
            throw new RuntimeException("Unauthorized");
        }

        advisorRequest.setRecommendation(request.getRecommendation());
        advisorRequest.setTargetPrice(request.getTargetPrice());
        advisorRequest.setReason(request.getReason());

        advisorRequestRepository.save(advisorRequest);

        return mapToAdvisorRequestResponse(advisorRequest);
    }

    public String deleteRequest(Long requestId, String email) {
        log.info("Deleting advisor request id={} for email={}", requestId, email);

        AdvisorRequest advisorRequest = advisorRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!advisorRequest.getAdvisor().getEmail().equals(email)) {
            throw new RuntimeException("Unauthorized");
        }

        advisorRequestRepository.delete(advisorRequest);

        return "Stock recommendation deleted successfully";
    }

}
