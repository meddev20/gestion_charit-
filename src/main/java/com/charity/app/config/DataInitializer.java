package com.charity.app.config;

import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Provider;
import com.charity.app.model.enums.Role;
import com.charity.app.model.enums.Category;
import com.charity.app.model.CharityAction;
import com.charity.app.repository.CharityActionRepository;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final PasswordEncoder passwordEncoder;
    private final CharityActionRepository charityActionRepository;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.seed-demo-data}")
    private boolean seedDemoData;

    @Override
    public void run(String... args) throws Exception {
        // Initialize Super Admin if a password was provided and it does not exist yet
        if (!adminPassword.isBlank() && userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = User.builder()
                    .firstName("Super")
                    .lastName("Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.SUPER_ADMIN)
                    .provider(Provider.LOCAL)
                    .build();
            userRepository.save(admin);
            System.out.println("Super Admin created: " + adminEmail);
        }

        if (!seedDemoData) {
            return;
        }

        // Initialize a Test Organisation Owner and Actions if not exists
        if (userRepository.findByEmail("org@charity.com").isEmpty()) {
            User orgOwner = User.builder()
                    .firstName("Org")
                    .lastName("Manager")
                    .email("org@charity.com")
                    .password(passwordEncoder.encode("org123"))
                    .role(Role.ADMIN)
                    .provider(Provider.LOCAL)
                    .build();
            userRepository.save(orgOwner);
            
            Organisation testOrg = Organisation.builder()
                    .name("Hope Charity Foundation")
                    .legalAddress("123 Giving Street, Casablanca")
                    .taxId("TAX-001-2026")
                    .primaryContact("+212 600 000 000")
                    .description("A sample organisation for testing purposes dedicated to education and health.")
                    .isApproved(true)
                    .owner(orgOwner)
                    .build();
            organisationRepository.save(testOrg);
            
            // Seed sample Actions
            CharityAction action1 = CharityAction.builder()
                    .title("School Supplies for All")
                    .description("Providing backpacks and books for 500 children in rural areas.")
                    .category(Category.EDUCATION)
                    .fundingGoal(new java.math.BigDecimal("50000"))
                    .amountRaised(new java.math.BigDecimal("12500"))
                    .location("Atlas Mountains")
                    .date(java.time.LocalDateTime.now().plusMonths(2))
                    .status(com.charity.app.model.enums.ActionStatus.ACTIVE)
                    .organisation(testOrg)
                    .build();
            
            CharityAction action2 = CharityAction.builder()
                    .title("Clean Water Project")
                    .description("Installing water filtration systems in remote villages.")
                    .category(Category.HEALTH)
                    .fundingGoal(new java.math.BigDecimal("100000"))
                    .amountRaised(new java.math.BigDecimal("45000"))
                    .location("Rif Region")
                    .date(java.time.LocalDateTime.now().plusMonths(3))
                    .status(com.charity.app.model.enums.ActionStatus.ACTIVE)
                    .organisation(testOrg)
                    .build();
            
            charityActionRepository.save(action1);
            charityActionRepository.save(action2);
            
            System.out.println("Org Manager, Organisation, and Sample Actions created");
        } else if (charityActionRepository.count() == 0) {
            // Seed sample Actions if users exist but actions don't
            User orgOwner = userRepository.findByEmail("org@charity.com").get();
            Organisation testOrg = organisationRepository.findAll().get(0);

            CharityAction action1 = CharityAction.builder()
                    .title("School Supplies for All")
                    .description("Providing backpacks and books for 500 children in rural areas.")
                    .category(Category.EDUCATION)
                    .fundingGoal(new java.math.BigDecimal("50000"))
                    .amountRaised(new java.math.BigDecimal("12500"))
                    .location("Atlas Mountains")
                    .date(java.time.LocalDateTime.now().plusMonths(2))
                    .status(com.charity.app.model.enums.ActionStatus.ACTIVE)
                    .organisation(testOrg)
                    .build();
            
            CharityAction action2 = CharityAction.builder()
                    .title("Clean Water Project")
                    .description("Installing water filtration systems in remote villages.")
                    .category(Category.HEALTH)
                    .fundingGoal(new java.math.BigDecimal("100000"))
                    .amountRaised(new java.math.BigDecimal("45000"))
                    .location("Rif Region")
                    .date(java.time.LocalDateTime.now().plusMonths(3))
                    .status(com.charity.app.model.enums.ActionStatus.ACTIVE)
                    .organisation(testOrg)
                    .build();
            
            charityActionRepository.save(action1);
            charityActionRepository.save(action2);
            System.out.println("Sample Actions created for existing organisation.");
        }
    }
}
