package com.stockadvisory.platform.advisor.controller;

import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.advisor.dto.*;
import com.stockadvisory.platform.advisor.entity.Advisor;
import com.stockadvisory.platform.advisor.service.AdvisorService;
import com.stockadvisory.platform.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/advisors")
@RequiredArgsConstructor
@Slf4j
public class AdvisorController {

    private  final AdvisorService advisorService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public String registerAdvisor(@Valid @RequestBody RegisterAdvisorRequest request){
        log.info("Register advisor request received for email={}", request.getEmail());

        return advisorService.register(request);

    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody LoginAdvisorRequest request){
        log.info("Advisor login request received for email={}", request.getEmail());
        return  advisorService.login(request);
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody java.util.Map<String, String> body) {
        String email = body == null ? null : body.get("email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        return ResponseEntity.ok(advisorService.requestPasswordReset(email.trim()));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody java.util.Map<String, String> body) {
        if (body == null || body.get("token") == null) {
            return ResponseEntity.badRequest().body("Reset token is required");
        }
        return ResponseEntity.ok(advisorService.resetPassword(body.get("token"), body.get("newPassword")));
    }

    @GetMapping("/profile")
    public String getProfile(){
        log.info("Advisor profile endpoint accessed");
        return "Welcome to the Advisor! Jwt Token is Valid";
    }

    @GetMapping("/me")
    public AdvisorResponse getMyProfile(Authentication authentication){
        log.info("Fetching advisor profile for email={}", authentication.getName());
        String email = authentication.getName();
        return
        advisorService.getLoginAdvisor(email);

    }

    @PutMapping("/me")
    public ResponseEntity<AdvisorResponse> updateAdvisor(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateAdvisorRequest request) {

        String token = authHeader.substring(7);
        String email = jwtService.extractEmail(token);
        log.info("Updating advisor profile for email={}", email);

        return ResponseEntity.ok(advisorService.updateAdvisor(email, request));
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody ChangePasswordRequest request) {

        String email = jwtService.extractEmail(authHeader.substring(7));
        log.info("Change-password request received for email={}", email);
        return ResponseEntity.ok(advisorService.changePassword(email, request));
    }

    @PostMapping("/requests")
    public ResponseEntity<String> createRequest(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateAdvisorRequest request) {

        String email = jwtService.extractEmail(authHeader.substring(7));
        log.info("Creating advisor stock request for email={} symbol={}", email, request.getStockSymbol());
        return ResponseEntity.ok(advisorService.createAdvisorRequest(email, request));
    }

    @GetMapping("/requests")
    public ResponseEntity<List<AdvisorRequestResponse>> getMyRequests(
            @RequestHeader("Authorization") String authHeader) {

        String email = jwtService.extractEmail(authHeader.substring(7));
        log.info("Fetching advisor requests for email={}", email);
        return ResponseEntity.ok(advisorService.getMyRequests(email));
    }
    @PutMapping("/requests/{requestId}")
    public ResponseEntity<AdvisorRequestResponse> updateRequest(
            @PathVariable Long requestId,
            @RequestHeader("Authorization") String authHeader,
            @RequestBody UpdateAdvisorRequestDto request) {

        String email = jwtService.extractEmail(authHeader.substring(7));
        log.info("Updating advisor request id={} for email={}", requestId, email);
        return ResponseEntity.ok(
                advisorService.updateRequest(requestId, email, request)
        );
    }

    @DeleteMapping("/requests/{requestId}")
    public ResponseEntity<String> deleteRequest(
            @PathVariable Long requestId,
            @RequestHeader("Authorization") String authHeader) {

        String email = jwtService.extractEmail(authHeader.substring(7));
        log.info("Deleting advisor request id={} for email={}", requestId, email);

        return ResponseEntity.ok(
                advisorService.deleteRequest(requestId, email)
        );
    }

}
