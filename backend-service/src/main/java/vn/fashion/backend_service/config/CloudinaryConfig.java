package vn.fashion.backend_service.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {
    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "doyptudz1",
                "api_key", "578587683726762",
                "api_secret", "ysX9i1bhvwj9qoqH5k27XmfM6rk"
        ));
    }
}
