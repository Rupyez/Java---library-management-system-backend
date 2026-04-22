package np.rduwal.authify.controllers;

import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.authify.io.ProfileRequest;
import np.rduwal.authify.io.ProfileResponse;
import np.rduwal.authify.service.EmailService;
import np.rduwal.authify.service.ProfileService;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j

public class ProfileController {

    private final ProfileService profileService;
    private final EmailService emailService;

    @PostMapping("/register")
    public ResponseEntity<ProfileResponse> register(@Valid @RequestBody ProfileRequest request) {
        ProfileResponse response = profileService.createProfile(request);

        try {
            emailService.sendWelcomeMail(request.getEmail(), request.getName());
        } catch (MessagingException e) {

            log.warn("Failed to send welcome email to {}: {}", request.getEmail(), e.getMessage());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

   @GetMapping("/profile")
    public ProfileResponse getProfile(@CurrentSecurityContext(expression = "authentication?.name")String email){
        return profileService.getProfile(email);
   }
}