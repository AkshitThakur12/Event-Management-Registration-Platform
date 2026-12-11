package com.eventplatform.auth;

import com.eventplatform.auth.dto.AuthResponse;
import com.eventplatform.auth.dto.LoginRequest;
import com.eventplatform.auth.dto.OrganizationResponse;
import com.eventplatform.auth.dto.RegisterRequest;
import com.eventplatform.common.exception.ConflictException;
import com.eventplatform.common.exception.ResourceNotFoundException;
import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import com.eventplatform.organization.Role;
import com.eventplatform.security.JwtService;
import com.eventplatform.security.OrganizationUserDetails;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        if (organizationRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An organization with this email already exists");
        }

        Organization organization = new Organization();
        organization.setName(request.name().trim());
        organization.setEmail(normalizedEmail);
        organization.setPasswordHash(passwordEncoder.encode(request.password()));
        organization.setPhone(trimToNull(request.phone()));
        organization.setDescription(trimToNull(request.description()));
        organization.setLogoUrl(trimToNull(request.logoUrl()));
        organization.setRole(Role.ORG);
        organization.setActive(true);

        Organization saved = organizationRepository.save(organization);
        OrganizationUserDetails userDetails = OrganizationUserDetails.from(saved);
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                OrganizationResponse.from(saved)
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        OrganizationUserDetails userDetails = (OrganizationUserDetails) authentication.getPrincipal();
        Organization organization = organizationRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                OrganizationResponse.from(organization)
        );
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getCurrentOrganization(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        if (!organization.isActive()) {
            throw new DisabledException("Organization account is deactivated");
        }
        return OrganizationResponse.from(organization);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
