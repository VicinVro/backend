package io.backend.demo.service.auth;

import io.backend.demo.db.auth.UserAuth;
import io.backend.demo.repository.auth.UserAuthRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAuthRepository userAuthRepository;

    public CustomUserDetailsService(UserAuthRepository userAuthRepository) {
        this.userAuthRepository = userAuthRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserAuth userAuth = userAuthRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        // Return a Spring Security UserDetails object
        return org.springframework.security.core.userdetails.User
                .withUsername(userAuth.getEmail())
                .password(userAuth.getPassword()) // Must be the hashed password (BCrypt, etc.)
                .build();
    }
}
