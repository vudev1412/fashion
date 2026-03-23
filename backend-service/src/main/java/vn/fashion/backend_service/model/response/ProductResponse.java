package vn.fashion.backend_service.model.response;

import lombok.Getter;
import lombok.Setter;
import vn.fashion.backend_service.common.ProductStatus;

import java.util.List;

@Getter
@Setter
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private ProductStatus status;
    private CategoryInfo category;
    private List<ImageInfo> images;
    private List<VariantInfo> variants;

    @Getter @Setter
    public static class CategoryInfo {
        private Long id;
        private String name;
    }

    @Getter @Setter
    public static class ImageInfo {
        private Long id;
        private String imageUrl;
        private Boolean isThumbnail;
    }

    @Getter @Setter
    public static class VariantInfo {
        private Long id;
        private String size;
        private String color;
        private String sku;
        private Double price;
        private Integer quantity;
    }
}
