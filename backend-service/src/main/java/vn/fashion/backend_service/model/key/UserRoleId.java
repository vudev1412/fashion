package vn.fashion.backend_service.model.key;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
public class UserRoleId implements Serializable {
    private Long userId;
    private Long roleId;
}
