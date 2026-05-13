package com.snloc.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
            "cloud_name", "di5xn3uyj",
            "api_key", "977869778637855",
            "api_secret", "_Mjf9hgN50OFsWqOWoV1GPkqLFY",
            "secure", true
        ));
    }
}
