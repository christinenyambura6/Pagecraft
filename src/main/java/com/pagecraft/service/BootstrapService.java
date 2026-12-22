package com.pagecraft.service;

import com.pagecraft.entity.AppUser;
import com.pagecraft.entity.Workspace;
import com.pagecraft.repository.AppUserRepository;
import com.pagecraft.repository.WorkspaceRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BootstrapService {

    private final AppUserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final PasswordEncoder passwordEncoder;

    public BootstrapService(
            AppUserRepository userRepository,
            WorkspaceRepository workspaceRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void initialize(String email, String password) {
        long unownedCount = workspaceRepository.countByOwnerIsNull();

        boolean hasEmail = email != null && !email.isBlank();
        boolean hasPassword = password != null && !password.isBlank();

        if (hasEmail != hasPassword) {
            throw new IllegalStateException(
                    "Both bootstrap email and password must be configured."
            );
        }

        if (!hasEmail) {
            if (unownedCount > 0) {
                throw new IllegalStateException(
                        "Existing workspaces need an owner. Configure "
                                + "PAGECRAFT_BOOTSTRAP_EMAIL and "
                                + "PAGECRAFT_BOOTSTRAP_PASSWORD."
                );
            }
            return;
        }

        String normalizedEmail = UserService.normalizeEmail(email);

        AppUser owner = userRepository.findByEmail(normalizedEmail)
                .orElseGet(() -> createBootstrapUser(
                        normalizedEmail,
                        password
                ));

        if (unownedCount > 0) {
            for (Workspace workspace :
                    workspaceRepository.findAllByOwnerIsNull()) {
                workspace.setOwner(owner);
            }
            workspaceRepository.flush();
        }
    }

    private AppUser createBootstrapUser(String email, String password) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setDisplayName(displayNameFrom(email));
        user.setPasswordHash(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    private String displayNameFrom(String email) {
        String localPart = email.substring(0, email.indexOf('@'));
        String cleaned = localPart.replaceAll("[._+-]+", " ").trim();

        if (cleaned.isEmpty()) {
            return "Pagecraft User";
        }

        String displayName = cleaned.substring(0, 1).toUpperCase()
                + cleaned.substring(1);

        return displayName.length() > 100
                ? displayName.substring(0, 100)
                : displayName;
    }
}
