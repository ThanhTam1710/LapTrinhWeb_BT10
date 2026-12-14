package vn.iotstar.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import vn.iotstar.entity.User;
import vn.iotstar.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("tamnt@hcmute.edu.vn").isEmpty()) {
            User tam = new User();
            tam.setFullName("Nguyễn Thanh Tâm");
            tam.setEmail("tamnt@hcmute.edu.vn");
            tam.setPassword(passwordEncoder.encode("123456"));
            tam.setImages("/images/avatar.jpg");
            userRepository.save(tam);
        }

        if (userRepository.findByEmail("admin@hcmute.edu.vn").isEmpty()) {
            User admin = new User();
            admin.setFullName("Quản Trị Viên (Admin)");
            admin.setEmail("admin@hcmute.edu.vn");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setImages("/images/avatar-admin.jpg");
            userRepository.save(admin);
        }
    }
}
