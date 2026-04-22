package np.rduwal.authify.service;

import lombok.RequiredArgsConstructor;
import np.rduwal.authify.entity.UserEntity;
import np.rduwal.authify.exception.EmailHandlerException;
import np.rduwal.authify.io.ProfileRequest;
import np.rduwal.authify.io.ProfileResponse;
import np.rduwal.authify.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private UserEntity convertToUserEntity(ProfileRequest request){
        return UserEntity.builder()
                .email(request.getEmail())
                .userId(UUID.randomUUID().toString())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .isAccountVerified(false)
                .resetOtpExpiredAt(0L)
                .verifyOtpExpiredAt(0L)
                .verifyOtp(null)
                .resetOtp(null)
                .build();
    }

    private ProfileResponse convertToProfileResponse(UserEntity newProfile){
        return ProfileResponse.builder()
                .name(newProfile.getName())
                .email(newProfile.getEmail())
                .userId(newProfile.getUserId())
                .isAccountVerified(newProfile.getIsAccountVerified())
                .build();
    }

    @Override
    public ProfileResponse createProfile(ProfileRequest request){
        UserEntity newProfile = convertToUserEntity(request);

        //validating user email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailHandlerException("Email already exists");
        }

        newProfile = userRepository.save(newProfile);
        return convertToProfileResponse(newProfile);
    }

    @Override
    public ProfileResponse getProfile(String email){
        UserEntity existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: "+ email));

        return convertToProfileResponse(existingUser);
    }
}