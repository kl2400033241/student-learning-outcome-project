package com.fsad.outcometrack.service;

import com.fsad.outcometrack.dto.auth.AuthResponse;
import com.fsad.outcometrack.dto.auth.LoginRequest;
import com.fsad.outcometrack.dto.auth.RegisterRequest;
import com.fsad.outcometrack.dto.user.UserResponse;
import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.Role;
import com.fsad.outcometrack.exception.DuplicateResourceException;
import com.fsad.outcometrack.exception.ResourceNotFoundException;
import com.fsad.outcometrack.mapper.DtoMapper;
import com.fsad.outcometrack.repository.UserRepository;
import com.fsad.outcometrack.security.JwtService;
import com.fsad.outcometrack.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Public self-registration always creates a STUDENT account. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        User user = userRepository.save(new User(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), Role.STUDENT));
        UserPrincipal principal = UserPrincipal.from(user);
        return new AuthResponse(jwtService.generateToken(principal), jwtService.getExpirationMs(), DtoMapper.toUser(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.getId()));
        return new AuthResponse(jwtService.generateToken(principal), jwtService.getExpirationMs(), DtoMapper.toUser(user));
    }

    @Transactional(readOnly = true)
    public UserResponse me(UserPrincipal principal) {
        return userRepository.findById(principal.getId())
                .map(DtoMapper::toUser)
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.getId()));
    }
}
