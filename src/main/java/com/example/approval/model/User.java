package com.example.approval.model;
import com.example.approval.model.enums.Role;
import java.time.Instant;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Data @NoArgsConstructor
@Document(collection="users")
public class User {
    @Id private String id;
    private String name;
    @Indexed(unique=true) private String email;
    private String passwordHash;
    private Role role;
    private Boolean active=true;
    private Integer activeRequestCount=0;
    private Instant lastLoginAt, createdAt, updatedAt;
    private Long version=0L;
}
