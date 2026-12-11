package com.eventplatform.security;

import com.eventplatform.organization.Organization;
import com.eventplatform.organization.OrganizationRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final OrganizationRepository organizationRepository;

    public CustomUserDetailsService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String normalizedEmail = username == null ? "" : username.trim();
        Organization organization = organizationRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Organization not found with email: " + normalizedEmail));

        if (!organization.isActive()) {
            throw new DisabledException("Organization account is deactivated");
        }

        return OrganizationUserDetails.from(organization);
    }
}
