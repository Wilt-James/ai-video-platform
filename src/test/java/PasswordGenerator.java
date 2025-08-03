import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        String encodedPassword = encoder.encode(password);
        System.out.println("原密码: " + password);
        System.out.println("BCrypt加密后: " + encodedPassword);
        
        // 验证密码是否正确
        boolean matches = encoder.matches(password, encodedPassword);
        System.out.println("密码验证: " + matches);
    }
}