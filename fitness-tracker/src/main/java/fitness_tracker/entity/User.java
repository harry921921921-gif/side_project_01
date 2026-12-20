package fitness_tracker.entity;

import fitness_tracker.enums.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 欄位本身是 utf8mb4_bin（大小寫敏感），所以程式一律先用 EmailNormalizer 轉成小寫再存/再查，
    // 不要依賴資料庫的排序規則來判斷「是不是同一個信箱」（見 V2__lowercase_user_emails.sql）
    @Column(nullable = false, unique = true, columnDefinition = "VARCHAR(255) COLLATE utf8mb4_bin")
    private String email;

    @Column(nullable = false)
    private String passwordHash;   // BCrypt 雜湊，永不存明碼

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private boolean enabled = true;

    // 故意留 nullable：早期還沒有 Flyway（當時用 ddl-auto=update），舊帳號這欄位加上去時是 NULL，
    // 用 getRole() 把 NULL 當成 USER 處理。要改成 NOT NULL 的話，記得用新的 Flyway migration 先補值再改欄位
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    public Long getId()               { return id; }
    public String getEmail()          { return email; }
    public String getPasswordHash()   { return passwordHash; }
    public String getDisplayName()    { return displayName; }
    public boolean isEnabled()        { return enabled; }
    public Role getRole()             { return role == null ? Role.USER : role; }
    public LocalDateTime getCreatedAt(){ return createdAt; }

    public void setEmail(String email)                { this.email = email; }
    public void setPasswordHash(String passwordHash)  { this.passwordHash = passwordHash; }
    public void setDisplayName(String displayName)    { this.displayName = displayName; }
    public void setEnabled(boolean enabled)           { this.enabled = enabled; }
    public void setRole(Role role)                    { this.role = role; }
}
