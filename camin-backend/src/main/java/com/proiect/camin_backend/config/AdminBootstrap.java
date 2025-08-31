package com.proiect.camin_backend.config;

import com.proiect.camin_backend.model.Role;
import com.proiect.camin_backend.model.User;
import com.proiect.camin_backend.model.FundingType;
import com.proiect.camin_backend.model.Gender;
import com.proiect.camin_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrap {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email:iulian.din@stud.acs.upb.ro}")    private String email;
    @Value("${app.admin.password:Admin1234!}")             private String password;
    @Value("${app.admin.fullName:Andrei Iulian Din}")            private String fullName;
    @Value("${app.admin.studyLevel:M}")                   private String studyLevel;
    @Value("${app.admin.year:1}")                         private Integer year;
    @Value("${app.admin.fundingType:BUDGET}")              private String fundingType;
    @Value("${app.admin.field:IS}")                       private String field;
    @Value("${app.admin.resetOnStartup:false}")
    private boolean resetOnStartup;

    @Bean
    CommandLineRunner seedAdmin() {
        return args -> {
            var existing = repo.findByEmail(email);
            if (existing.isPresent()) {


                User admin = existing.get();
                // Optional: adu la zi restul campurilor (dar NU atinge parola)
                admin.setFullName(fullName);
                admin.setFaculty("ACS");
                admin.setField(field);
                admin.setStudyLevel(studyLevel);
                admin.setYear(year);
                admin.setFundingType(FundingType.valueOf(fundingType.toUpperCase()));
                admin.setGender(Gender.M); // Default pentru admin
                admin.setExemption("none");
                admin.setExemptionPct(0);
                if (resetOnStartup) {
                    admin.setPasswordHash(encoder.encode(password));
                    admin.setMustChangePassword(true);
                    log.warn("Admin password was RESET from config for {}", email);
                }
                if (admin.getCreatedAt() == null) admin.setCreatedAt(Instant.now());
                repo.save(admin);
                log.info("Admin exists, keeping current password: {}", email);
            } else {
                User admin = new User();
                admin.setEmail(email);
                admin.setPasswordHash(encoder.encode(password)); // setare initiala
                admin.setFullName(fullName);
                admin.setFaculty("ACS");
                admin.setField(field);
                admin.setStudyLevel(studyLevel);
                admin.setYear(year);
                admin.setFundingType(FundingType.valueOf(fundingType.toUpperCase()));
                admin.setGender(Gender.M); // Default pentru admin
                admin.setExemption("none");
                admin.setExemptionPct(0);
                admin.setRole(Role.ADMIN);
                admin.setMustChangePassword(true);
                admin.setCreatedAt(Instant.now());
                repo.save(admin);
                log.info("Admin created: {}", email);
            }
        };
    }

}
