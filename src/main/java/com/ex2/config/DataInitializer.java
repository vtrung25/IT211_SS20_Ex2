package com.ex2.config;

import com.ex2.model.Account;
import com.ex2.model.Artwork;
import com.ex2.model.Role;
import com.ex2.repository.AccountRepository;
import com.ex2.repository.ArtworkRepository;
import com.ex2.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final ArtworkRepository artworkRepository;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void init() {

        Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build()));

        Role artistRole = roleRepository.findByRoleName("ROLE_ARTIST")
                .orElseGet(() -> roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build()));

        Account adminAccount = accountRepository.findByUsername("admin")
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("password123"))
                        .isActive(true)
                        .roles(Stream.of(adminRole).collect(Collectors.toSet()))
                        .build()));

        Account artist1Account = accountRepository.findByUsername("artist1")
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .username("artist1")
                        .password(passwordEncoder.encode("password123"))
                        .isActive(true)
                        .roles(Stream.of(artistRole).collect(Collectors.toSet()))
                        .build()));

        Account artist2Account = accountRepository.findByUsername("artist2")
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .username("artist2")
                        .password(passwordEncoder.encode("password123"))
                        .isActive(true)
                        .roles(Stream.of(artistRole).collect(Collectors.toSet()))
                        .build()));

        if (artworkRepository.count() == 0) {
            artworkRepository.save(Artwork.builder()
                    .title("Mona Lisa Copy")
                    .description("A replica of Mona Lisa by artist 1.")
                    .isPublished(true)
                    .owner(artist1Account)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Private Sketch 1")
                    .description("Artist 1's secret sketch.")
                    .isPublished(false)
                    .owner(artist1Account)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Starry Night Copy")
                    .description("A replica of Starry Night by artist 2.")
                    .isPublished(true)
                    .owner(artist2Account)
                    .build());

            artworkRepository.save(Artwork.builder()
                    .title("Private Sketch 2")
                    .description("Artist 2's secret sketch.")
                    .isPublished(false)
                    .owner(artist2Account)
                    .build());
        }
    }
}
