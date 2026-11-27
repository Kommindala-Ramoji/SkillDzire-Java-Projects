package com.skilldezire.ems.service;

import com.skilldezire.ems.dto.RegisterRequest;
import com.skilldezire.ems.model.Role;
import com.skilldezire.ems.model.User;
import com.skilldezire.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling user account lookup and registration for Spring Security authentication.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a {@link UserDetails} instance by username for Spring Security.
     *
     * @param username the account username
     * @return matching {@link User} entity
     * @throws UsernameNotFoundException if no user matches the username
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    /**
     * Registers a new application user with an encoded password.
     *
     * @param request         registration request payload
     * @param passwordEncoder encoder used to hash the raw password
     * @return persisted {@link User} entity
     */
    @Transactional
    public User registerUser(RegisterRequest request, PasswordEncoder passwordEncoder) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + request.getEmail());
        }

        Role assignedRole = request.getRole() != null ? request.getRole() : Role.EMPLOYEE;

        User user = User.builder()
                .username(request.getUsername().trim())
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(assignedRole)
                .enabled(true)
                .build();

        return userRepository.save(user);
    }
}
