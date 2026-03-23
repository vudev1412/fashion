package vn.fashion.backend_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.model.key.UserRoleId;

@Entity
@Table(name = "user_role")
@Getter
@Setter
public class UserRole {
    @EmbeddedId
    private UserRoleId id = new UserRoleId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId")
    private Role role;
}
