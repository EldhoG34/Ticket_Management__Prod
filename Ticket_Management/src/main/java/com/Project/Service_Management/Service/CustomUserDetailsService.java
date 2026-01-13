package com.Project.Service_Management.Service;

import com.Project.Service_Management.Entity.CustomUserDetails;
import com.Project.Service_Management.Entity.User;
import com.Project.Service_Management.Repository.UserRepository;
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
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {
        System.out.println(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        System.out.println("🗄️ Password from DB (hashed): " + user.getPassword());
        user.getRoles().forEach(role ->
                System.out.println("🔑 Role from DB: " + role.getName())
        );
        return new CustomUserDetails(user);
    }
}
