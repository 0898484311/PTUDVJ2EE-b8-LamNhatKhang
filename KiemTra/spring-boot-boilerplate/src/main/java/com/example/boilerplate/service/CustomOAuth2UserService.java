package com.example.boilerplate.service;

import com.example.boilerplate.entity.User;
import com.example.boilerplate.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // Gọi lên Google để lấy thông tin user
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = (String) attributes.get("email");

        // Kiểm tra xem User đã có trong database chưa
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            // Chưa có thì tạo mới và lưu vào MySQL
            user = new User();
            user.setEmail(email);
            // Dùng email làm username hiển thị cho tài khoản Google
            user.setUsername(email); 
            user.setRole("USER"); // Mặc định role USER
            user.setProvider("GOOGLE"); // Đánh dấu nguồn từ Google
            userRepository.save(user);
        } else {
            // Cập nhật lại provider nếu trùng email
            if (!"GOOGLE".equals(user.getProvider())) {
                user.setProvider("GOOGLE");
                userRepository.save(user);
            }
        }

        // Trả về OAuth2User theo chuẩn Spring Security kèm theo Role từ Database
        return new DefaultOAuth2User(
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())),
                attributes,
                "email" // Dùng "email" làm key để hiển thị tên user trên Navbar (sec:authentication="name")
        );
    }
}
