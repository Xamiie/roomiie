package com.roommate.platform.user;

import com.roommate.platform.common.error.AuthenticationException;
import com.roommate.platform.common.error.UserException;
import com.roommate.platform.common.geo.CurrencyService;
import com.roommate.platform.security.JwtService;
import com.roommate.platform.user.dto.AuthResponse;
import com.roommate.platform.user.dto.LoginRequest;
import com.roommate.platform.user.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CurrencyService currencyService;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserException("USR_001", "Email is already registered");
        }

        String derivedCurrency = currencyService.getDefaultCurrencyForCountry(request.country());

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .country(request.country().toUpperCase())
                .currency(derivedCurrency)
                .role(Role.USER)
                .isEmailVerified(false)
                .emailVerificationCode(generateVerificationCode())
                .verificationCodeExpiry(OffsetDateTime.now().plusHours(24))
                .build();

        userRepository.save(user);

        // TODO: Send verification email asynchronously
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthenticationException("AUTH_001", "Invalid email or password"));

        if (user.isLocked()) {
            throw new AuthenticationException("AUTH_003", "Account is locked due to multiple failed login attempts. Please reset password or contact support.");
        }

        if (!user.isEmailVerified()) {
            throw new AuthenticationException("AUTH_004", "Email not verified. Please verify your email before logging in.");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            user.resetFailedLoginAttempts();
            userRepository.save(user);
        } catch (BadCredentialsException e) {
            user.incrementFailedLoginAttempts();
            userRepository.save(user);
            throw new AuthenticationException("AUTH_001", "Invalid email or password");
        }

        CustomUserDetailsService.CustomUserDetails userDetails = new CustomUserDetailsService.CustomUserDetails(user);

        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        return new AuthResponse(jwtToken, refreshToken, "Bearer", jwtExpiration / 1000);
    }

    @Transactional
    public void verifyEmail(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserException("USR_002", "User not found"));

        if (user.isEmailVerified()) {
            throw new UserException("USR_003", "Email already verified");
        }

        if (user.getVerificationCodeExpiry().isBefore(OffsetDateTime.now())) {
            throw new UserException("USR_004", "Verification code expired");
        }

        if (!code.equals(user.getEmailVerificationCode())) {
            throw new UserException("USR_005", "Invalid verification code");
        }

        user.setEmailVerified(true);
        user.setEmailVerificationCode(null);
        user.setVerificationCodeExpiry(null);
        userRepository.save(user);
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
