package com.ex2.service;

import com.ex2.dto.ArtworkDTO;
import com.ex2.model.Account;
import com.ex2.model.Artwork;
import com.ex2.repository.AccountRepository;
import com.ex2.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public List<ArtworkDTO> getArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Unauthorized");
        }

        String username = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        boolean isAdmin = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        boolean isArtist = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ARTIST"));

        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Long currentUserId = account.getId();

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(artwork -> {
                    if (isAdmin) {
                        return true;
                    }
                    if (isArtist) {
                        return artwork.isPublished() || 
                               (artwork.getOwner() != null && artwork.getOwner().getId().equals(currentUserId));
                    }
                    return false;
                })
                .map(artwork -> ArtworkDTO.builder()
                        .id(artwork.getId())
                        .title(artwork.getTitle())
                        .description(artwork.getDescription())
                        .isPublished(artwork.isPublished())
                        .ownerId(artwork.getOwner() != null ? artwork.getOwner().getId() : null)
                        .build())
                .collect(Collectors.toList());
    }
}
