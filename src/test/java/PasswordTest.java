import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String plainPassword = "123456";
        String hashedPassword = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi";
        
        System.out.println("明文密码: " + plainPassword);
        System.out.println("数据库密码: " + hashedPassword);
        
        boolean matches = encoder.matches(plainPassword, hashedPassword);
        System.out.println("密码匹配结果: " + matches);
        
        // 生成新的密码哈希
        String newHash = encoder.encode(plainPassword);
        System.out.println("新生成的哈希: " + newHash);
        
        boolean newMatches = encoder.matches(plainPassword, newHash);
        System.out.println("新哈希匹配结果: " + newMatches);
    }
}