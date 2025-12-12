package com.bank.branchportal.service;

import com.bank.branchportal.dto.UserDTO;
import com.bank.branchportal.entity.Role;
import com.bank.branchportal.entity.User;
import com.bank.branchportal.mapper.UserMapper;
import com.bank.branchportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<UserDTO> getUserById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toDTO);
    }

    public Optional<UserDTO> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(userMapper::toDTO);
    }

    public UserDTO createUser(UserDTO userDTO, String rawPassword) {
        return createUser(userDTO, rawPassword, null);
    }

    public UserDTO createUser(UserDTO userDTO, String rawPassword, Set<Role> roles) {
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setEmail(userDTO.getEmail());
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setPhone(userDTO.getPhone());
        user.setIsActive(userDTO.getIsActive() != null ? userDTO.getIsActive() : true);
        user.setIsLocked(userDTO.getIsLocked() != null ? userDTO.getIsLocked() : false);
        user.setFailedLoginAttempts(userDTO.getFailedLoginAttempts() != null ? userDTO.getFailedLoginAttempts() : 0);
        user.setMfaEnabled(userDTO.getMfaEnabled() != null ? userDTO.getMfaEnabled() : false);

        // Assign roles if provided
        if (roles != null && !roles.isEmpty()) {
            user.getRoles().addAll(roles);
        }

        User savedUser = userRepository.save(user);
        return userMapper.toDTO(savedUser);
    }

    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Check for unique constraints
        if (!user.getUsername().equals(userDTO.getUsername()) &&
            userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (!user.getEmail().equals(userDTO.getEmail()) &&
            userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setPhone(userDTO.getPhone());
        user.setIsActive(userDTO.getIsActive());
        user.setIsLocked(userDTO.getIsLocked());
        user.setMfaEnabled(userDTO.getMfaEnabled());

        User savedUser = userRepository.save(user);
        return userMapper.toDTO(savedUser);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found");
        }
        userRepository.deleteById(id);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public void recordLoginAttempt(String username, boolean successful) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (successful) {
                user.resetFailedLoginAttempts();
                user.setLastLoginAt(LocalDateTime.now());
            } else {
                user.incrementFailedLoginAttempts();
                if (user.getFailedLoginAttempts() >= 3) {
                    user.setIsLocked(true);
                }
            }
            userRepository.save(user);
        }
    }

    public void unlockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setIsLocked(false);
        user.resetFailedLoginAttempts();
        userRepository.save(user);
    }

    public long getActiveUserCount() {
        return userRepository.countActiveUsers();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .disabled(!user.getIsActive())
                .accountLocked(user.getIsLocked())
                .authorities(getAuthorities(user))
                .build();
    }

    private SimpleGrantedAuthority[] getAuthorities(User user) {
        return user.getRoles().stream()
                .map(Role::getName)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toArray(SimpleGrantedAuthority[]::new);
    }
}