package np.rduwal.authify.controllers;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.authify.entity.UserEntity;
import np.rduwal.authify.io.AuthRequest;
import np.rduwal.authify.io.AuthResponse;
import np.rduwal.authify.repository.UserRepository;
import np.rduwal.authify.service.AppUserDetailsService;
import np.rduwal.authify.service.EmailService;
import np.rduwal.authify.utils.JwtUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService appUserDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            final UserDetails userDetails = appUserDetailsService.loadUserByUsername(request.getEmail());
            final String jwtToken = jwtUtil.generateToken(userDetails);

            ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();

            log.info("User logged in: {}", request.getEmail());
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(new AuthResponse(request.getEmail(), jwtToken));

        } catch (BadCredentialsException ex) {
            return error(HttpStatus.BAD_REQUEST, "Email or password is incorrect");
        } catch (DisabledException ex) {
            return error(HttpStatus.UNAUTHORIZED, "Account is disabled.");
        } catch (Exception ex) {
            log.error("Authentication failed for {}: {}", request.getEmail(), ex.getMessage());
            return error(HttpStatus.UNAUTHORIZED, "Authentication failed.");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(success("Logged out successfully"));
    }

    @GetMapping("/is-authenticated")
    public ResponseEntity<Boolean> isAuthenticated(
            @CurrentSecurityContext(expression = "authentication?.name") String email) {
        return ResponseEntity.ok(email != null);
    }

    @PostMapping("/send-verify-otp")
    public ResponseEntity<?> sendVerifyOtp(
            @CurrentSecurityContext(expression = "authentication?.name") String email) {
        try {
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (user.getIsAccountVerified()) {
                return error(HttpStatus.BAD_REQUEST, "Account is already verified.");
            }

            String otp = generateOtp();
            long expiry = System.currentTimeMillis() + (5 * 60 * 1000);

            user.setVerifyOtp(otp);
            user.setVerifyOtpExpiredAt(expiry);
            userRepository.save(user);

            emailService.sendVerifyOtpMail(user.getEmail(), user.getName(), otp);
            log.info("Verify OTP sent to: {}", email);
            return ResponseEntity.ok(success("Verification OTP sent to " + email));

        } catch (UsernameNotFoundException ex) {
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (MessagingException ex) {
            log.error("Failed to send verify OTP email to {}: {}", email, ex.getMessage());
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send OTP email.");
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(
            @CurrentSecurityContext(expression = "authentication?.name") String email,
            @RequestBody Map<String, String> body) {
        try {
            String otp = body.get("otp");
            if (otp == null || otp.isBlank()) {
                return error(HttpStatus.BAD_REQUEST, "OTP is required.");
            }

            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (user.getIsAccountVerified()) {
                return error(HttpStatus.BAD_REQUEST, "Account is already verified.");
            }
            if (user.getVerifyOtp() == null || !user.getVerifyOtp().equals(otp)) {
                return error(HttpStatus.BAD_REQUEST, "Invalid OTP.");
            }
            if (System.currentTimeMillis() > user.getVerifyOtpExpiredAt()) {
                return error(HttpStatus.BAD_REQUEST, "OTP has expired. Please request a new one.");
            }

            user.setIsAccountVerified(true);
            user.setVerifyOtp(null);
            user.setVerifyOtpExpiredAt(0L);
            userRepository.save(user);

            log.info("Account verified for: {}", email);
            return ResponseEntity.ok(success("Account verified successfully."));

        } catch (UsernameNotFoundException ex) {
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @PostMapping("/send-reset-otp")
    public ResponseEntity<?> sendResetOtp(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            if (email == null || email.isBlank()) {
                return error(HttpStatus.BAD_REQUEST, "Email is required.");
            }

            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            String otp = generateOtp();
            long expiry = System.currentTimeMillis() + (5 * 60 * 1000);

            user.setResetOtp(otp);
            user.setResetOtpExpiredAt(expiry);
            userRepository.save(user);

            emailService.sendResetPasswordOtpMail(user.getEmail(), user.getName(), otp);
            log.info("Reset OTP sent to: {}", email);
            return ResponseEntity.ok(success("Password reset OTP sent to " + email));

        } catch (UsernameNotFoundException ex) {
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (MessagingException ex) {
            log.error("Failed to send reset OTP email: {}", ex.getMessage());
            return error(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send OTP email.");
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String otp = body.get("otp");
            String newPassword = body.get("newPassword");

            if (email == null || otp == null || newPassword == null
                    || email.isBlank() || otp.isBlank() || newPassword.isBlank()) {
                return error(HttpStatus.BAD_REQUEST, "Email, OTP, and new password are required.");
            }

            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
                return error(HttpStatus.BAD_REQUEST, "Invalid OTP.");
            }
            if (System.currentTimeMillis() > user.getResetOtpExpiredAt()) {
                return error(HttpStatus.BAD_REQUEST, "OTP has expired. Please request a new one.");
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            user.setResetOtp(null);
            user.setResetOtpExpiredAt(0L);
            userRepository.save(user);

            log.info("Password reset successful for: {}", email);
            return ResponseEntity.ok(success("Password reset successfully."));

        } catch (UsernameNotFoundException ex) {
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    private String generateOtp() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    private Map<String, Object> success(String message) {
        return Map.of("error", false, "message", message);
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", true, "message", message));
    }
}