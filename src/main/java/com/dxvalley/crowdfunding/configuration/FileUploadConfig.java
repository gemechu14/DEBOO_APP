package com.dxvalley.crowdfunding.configuration;

// Cloudinary imports - commented out for local file storage
// import com.cloudinary.Cloudinary;
// import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
// import java.util.HashMap;
// import java.util.Map;

@Configuration
public class FileUploadConfig {
    
    // Cloudinary configuration - commented out for local file storage
    /*
    @Value("${cloudinary.cloud_name}")
    private String cloudName;
    
    @Value("${cloudinary.api_key}")
    private String apiKey;
    
    @Value("${cloudinary.api_secret}")
    private String apiSecret;
    
    @Bean
    public Cloudinary cloudinaryConfig() {
        try {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", cloudName);
            config.put("api_key", apiKey);
            config.put("api_secret", apiSecret);
            return new Cloudinary(config);
        } catch (Exception ex) {
            throw new IllegalStateException("Error creating Cloudinary bean.", ex);
        }
    }
    */
}
