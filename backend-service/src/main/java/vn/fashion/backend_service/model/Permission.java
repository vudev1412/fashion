package vn.fashion.backend_service.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.HttpMethodEnum;

@Entity
@Table(name = "permission", indexes = {
        @Index(name = "idx_permission_url", columnList = "url")
})
@Getter
@Setter
public class Permission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String url;
    private String description;

    @Enumerated(EnumType.STRING)
    private HttpMethodEnum method;
}
