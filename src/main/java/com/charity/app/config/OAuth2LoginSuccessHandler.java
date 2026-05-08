package com.charity.app.config;

import com.charity.app.model.User;
import com.charity.app.model.enums.Provider;
import com.charity.app.model.enums.Role;
import com.charity.app.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws ServletException, IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        
        userRepository.findByEmail(email).ifPresentOrElse(
            user -> {
                // Update if needed, though usually provider stays the same
                if (user.getProvider() != Provider.GOOGLE) {
                    user.setProvider(Provider.GOOGLE);
                    userRepository.save(user);
                }
            },
            () -> {
                // Create new user
                String[] nameParts = name != null ? name.split(" ") : new String[]{"Google", "User"};
                User newUser = User.builder()
                        .email(email)
                        .firstName(nameParts[0])
                        .lastName(nameParts.length > 1 ? nameParts[1] : "")
                        .password(UUID.randomUUID().toString()) // Random password for OAuth2 users
                        .role(Role.USER)
                        .provider(Provider.GOOGLE)
                        .build();
                userRepository.save(newUser);
            }
        );

        super.setDefaultTargetUrl("/dashboard");
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
