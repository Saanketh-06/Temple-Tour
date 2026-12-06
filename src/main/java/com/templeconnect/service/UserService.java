
        package com.templeconnect.service;

        import com.templeconnect.entity.User;
        import com.templeconnect.repository.UserRepository;

        import org.springframework.security.crypto.password.PasswordEncoder;
        import org.springframework.stereotype.Service;

        @Service
        public class UserService {

        private final JwtService jwtService;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        // Constructor injection
        public UserService(
                UserRepository userRepository,
                PasswordEncoder passwordEncoder,
                JwtService jwtService) {

                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
        }

        // User Registration
        public User registerUser(User user) {

                if (userRepository.existsByEmail(user.getEmail())) {
                throw new RuntimeException("Email already registered");
                }

                user.setRole("USER");

                user.setPasswordHash(
                        passwordEncoder.encode(user.getPasswordHash())
                );

                return userRepository.save(user);
        }

        // User Login with JWT
        public String login(String email, String rawPassword) {

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid email or password!"
                                )
                        );

                boolean passwordMatches = passwordEncoder.matches(
                        rawPassword,
                        user.getPasswordHash()
                );

                if (!passwordMatches) {
                throw new RuntimeException(
                        "Invalid email or password!"
                );
                }

                // Generate JWT token
                return jwtService.generateToken(user.getEmail(), user.getRole());
        }

        public User getUserProfile(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );
        }


        // Update user profile
        public User updateUserProfile(String email, String fullName) {

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException("User not found")
                        );

                user.setFullName(fullName);

                return userRepository.save(user);
        }


        // Change User Password
        public void changePassword(
                String email,
                String currentPassword,
                String newPassword) {

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException("User not found")
                        );

                // Verify current password
                if (!passwordEncoder.matches(
                        currentPassword,
                        user.getPasswordHash())) {

                throw new RuntimeException(
                        "Current password is incorrect!"
                );
                }

                // Encode and save new password
                user.setPasswordHash(
                        passwordEncoder.encode(newPassword)
                );

                userRepository.save(user);
        }


public User completeVerifiedRegistration(
        String fullName,
        String email,
        String encodedPassword) {

    if (userRepository.existsByEmail(email)) {
        throw new IllegalArgumentException(
                "Email already registered."
        );
    }

    User user = new User();
    user.setFullName(fullName);
    user.setEmail(email);
    user.setPasswordHash(encodedPassword);
    user.setRole("USER");

    return userRepository.save(user);
}



        }
