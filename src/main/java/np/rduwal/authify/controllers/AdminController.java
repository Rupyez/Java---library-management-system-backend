package np.rduwal.authify.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.authify.enums.Role;
import np.rduwal.authify.repository.UserRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1.0/admin")
@RequiredArgsConstructor

public class AdminController {
    private final UserRepository userRepository;

   private Role parseRole(String roleStr){
       if(roleStr == null || roleStr.isBlank()) throw new IllegalArgumentException("Role must not be blank.");
      return Role.valueOf(roleStr.toUpperCase());
   }

   private Map<String, Object> success(String message){
       return Map.of("error", false, "message", message);
   }
}
