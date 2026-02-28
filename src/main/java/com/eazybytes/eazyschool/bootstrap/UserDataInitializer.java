package com.eazybytes.eazyschool.bootstrap;

import com.eazybytes.eazyschool.model.AppUser;
import com.eazybytes.eazyschool.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserDataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserDataInitializer(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfMissing("admin", "DemoSecu@12345", "admin");
        createUserIfMissing("user", "DemoSecu@12345", "read");
    }

    private void createUserIfMissing(String username, String rawPassword, String authority) {
        if (appUserRepository.findByUsername(username).isPresent()) {
            return;
        }

        AppUser appUser = new AppUser();
        appUser.setUsername(username);
        appUser.setPassword(passwordEncoder.encode(rawPassword));
        appUser.setAuthority(authority);
        appUser.setEnabled(true);
        appUserRepository.save(appUser);
    }
}
