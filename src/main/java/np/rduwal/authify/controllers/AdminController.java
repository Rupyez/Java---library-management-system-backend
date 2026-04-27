package np.rduwal.authify.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.rduwal.authify.entity.UserEntity;
import np.rduwal.authify.enums.Role;
import np.rduwal.authify.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1.0/admin")
@RequiredArgsConstructor

public class AdminController {
    private final UserRepository userRepository;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers(){
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(u -> Map.<String, Object>of(
                        "userId", u.getUserId(),
                        "name", u.getName(),
                        "email", u.getEmail(),
                        "isAccountVerified", u.getIsAccountVerified(),
                        "roles", u.getRoles().stream().map(Role::name).collect(Collectors.toSet())
                ))
                .toList();
        return ResponseEntity.ok(users);
    }


    @PatchMapping("/users/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserRoles(@PathVariable String userId){
        try{
           UserEntity user = userRepository.findByUserId(userId);
            Set<String> roles = user.getRoles().stream()
                    .map(Role::name).collect(Collectors.toSet());

            return ResponseEntity.ok(Map.of("userId", userId, "roles", roles));
        }catch(UsernameNotFoundException ex){
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }


    @PatchMapping("/users/{userId}/roles/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRoles(@PathVariable String userId, @RequestBody Map<String, String> body){
        try{
            Role role = parseRole(body.get("role"));
            UserEntity user = userRepository.findByUserId(userId);

            Set<Role> roles = new HashSet<>(user.getRoles());
            roles.add(role);
            user.setRoles(roles);
            userRepository.save(user);

            log.info("Role {} assigned to user {}", role, userId);
            return ResponseEntity.ok(success("Role " + role.name() + " assigned successfully."));
        }catch (IllegalArgumentException ex){
            return error (HttpStatus.BAD_REQUEST, "Invalid role. Valid: ROLE_USER, ROLE_ADMIN, ROLE_SUPER_ADMIN");
        }catch (UsernameNotFoundException ex){
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }


    @PatchMapping("/users/{userId}/roles/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> revokeRole(@PathVariable String userId, @RequestBody Map<String, String>body){
        try{
            Role role = parseRole(body.get("role"));
            if(role == Role.ROLE_USER){
                return error(HttpStatus.BAD_REQUEST, "Cannot revoke base ROLE_USER");

                UserEntity user = userRepository.findByUserId(userId);
                Set<Role> roles = new HashSet<>(user.getRoles());
                roles.remove(role);
                user.setRoles(roles);
                userRepository.save(user);
                log.info("Role {} revoked from user {}", role, userId);
                return ResponseEntity.ok(success("Role " + role.name() + " revoked successfully."));
            }
        }catch (IllegalArgumentException ex){
            return error(HttpStatus.BAD_REQUEST, "Invalid role. Valid:ROLE_USER, ROLE_ADMIN, ROLE_SUPER_ADMIN");
        }catch (UsernameNotFoundException ex){
            return error(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }


   private Role parseRole(String roleStr){
       if(roleStr == null || roleStr.isBlank()) throw new IllegalArgumentException("Role must not be blank.");
      return Role.valueOf(roleStr.toUpperCase());
   }

   private Map<String, Object> success(String message){
       return Map.of("error", false, "message", message);
   }

   private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message){
       return ResponseEntity.status(status).body(Map.of("error", true, "message", message));
   }
}
