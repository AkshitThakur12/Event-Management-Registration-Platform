package com.eventplatform;

import com.eventplatform.organization.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedData {
    @Bean CommandLineRunner seed(OrganizationRepository repository, PasswordEncoder encoder) { return args -> {
        if (!repository.existsByEmailIgnoreCase("admin@eventcraft.local")) { Organization admin = new Organization(); admin.setName("EventCraft Admin"); admin.setEmail("admin@eventcraft.local"); admin.setPasswordHash(encoder.encode("Admin@123")); admin.setRole(Role.ADMIN); repository.save(admin); }
        if (!repository.existsByEmailIgnoreCase("organizer@eventcraft.local")) { Organization org = new Organization(); org.setName("Demo Organization"); org.setEmail("organizer@eventcraft.local"); org.setPasswordHash(encoder.encode("Organizer@123")); org.setRole(Role.ORG); repository.save(org); }
    }; }
}
