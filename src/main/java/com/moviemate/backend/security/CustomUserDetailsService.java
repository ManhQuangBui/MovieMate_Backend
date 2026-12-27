package com.moviemate.backend.security;

import com.moviemate.backend.entity.User;
import com.moviemate.backend.repository.UserRepository;
import com.moviemate.backend.repository.UserRoleRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public CustomUserDetailsService(UserRepository userRepository, UserRoleRepository userRoleRepository) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // 1. Nạp roles dạng ROLE_SUPER_ADMIN, ROLE_COUNTER_STAFF, ROLE_CUSTOMER...
        userRoleRepository.findRoleCodesByUserId(user.getUserId())
                .forEach(code -> authorities.add(new SimpleGrantedAuthority("ROLE_" + code.toUpperCase())));
        // 2. Nạp permissions dạng USER_MANAGE, MOVIE_MANAGE, TICKET_SCAN...
        userRoleRepository.findPermissionCodesByUserId(user.getUserId())
                .forEach(code -> authorities.add(new SimpleGrantedAuthority(code.toUpperCase())));
        boolean blocked = "blocked".equalsIgnoreCase(user.getStatus());
        boolean inactive = "inactive".equalsIgnoreCase(user.getStatus());
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                !inactive,   // enabled
                true,        // accountNonExpired
                true,        // credentialsNonExpired
                !blocked,    // accountNonLocked
                authorities
        );
    }
}
