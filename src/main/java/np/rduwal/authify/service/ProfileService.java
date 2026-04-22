package np.rduwal.authify.service;

import np.rduwal.authify.io.ProfileRequest;
import np.rduwal.authify.io.ProfileResponse;

public interface ProfileService {

    ProfileResponse createProfile (ProfileRequest request);
    ProfileResponse getProfile(String email);
}
