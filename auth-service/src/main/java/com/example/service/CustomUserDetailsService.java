package com.example.service;

import com.example.common.security.SecurityUserDetailsFactory;
import com.example.entity.User;
import com.example.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        User.UserRole role = user.getRole() == null ? User.UserRole.USER : user.getRole();

        return SecurityUserDetailsFactory.create(
            user.getUsername(),
            user.getPassword(),
            role.name(),
            user.getStatus() == User.UserStatus.SUSPENDED,
            user.getStatus() != User.UserStatus.ACTIVE
        );
    }
}
