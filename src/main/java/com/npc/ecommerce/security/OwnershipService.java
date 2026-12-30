package com.npc.ecommerce.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.npc.ecommerce.entity.Users;
import com.npc.ecommerce.repository.UserRepository;

@Service
public class OwnershipService {

    @Autowired
    private UserRepository userRepository;

    public Users getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AccessDeniedException("User not found"));
    }

    public void checkOwnership(Long userId) {

        Users currentUser = getCurrentUser();

        if (!currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkOwnershipOrAdmin(Long userId) {

        Users currentUser = getCurrentUser();

        if ("ADMIN".equals(currentUser.getRole())) {
            return;
        }

        if (!currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("Access denied");
        }
    }
}