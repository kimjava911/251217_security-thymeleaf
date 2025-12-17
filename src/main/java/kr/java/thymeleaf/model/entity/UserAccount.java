package kr.java.thymeleaf.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserAccount extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;

    private Boolean enabled = true;  // 계정 활성화 여부

    public UserAccount(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.enabled = true;
        this.provider = "local";  // 일반 가입 사용자
    }

    // OAuth2 관련 필드
    private String provider;      // "local", "github", "google" 등
    private String providerId;    // OAuth2 제공자에서의 사용자 ID

    // OAuth2 회원가입용 생성자
    public UserAccount(String username, String role, String provider, String providerId) {
        this.username = username;
        this.role = role;
        this.provider = provider;
        this.providerId = providerId;
        this.enabled = true;
        // OAuth2 사용자는 비밀번호 없음
        this.password = "";
    }
}