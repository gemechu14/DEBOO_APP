package com.dxvalley.crowdfunding.fileUploadManager;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@Slf4j
public class FileController {
    
    @Value("${file.upload.directory:upload}")
    private String uploadDirectory;
    
    @GetMapping("/uploads/**")
    public ResponseEntity<Resource> getFile(HttpServletRequest request) {
        try {
            // Get the full request path (e.g., /uploads/1770896032701_3.webp)
            String requestPath = request.getRequestURI();
            
            // Extract filename from path (remove /uploads/ prefix)
            // Decode %20 etc. so files with spaces in older uploads are still found
            String filename = URLDecoder.decode(requestPath.replaceFirst("^/uploads/", ""), StandardCharsets.UTF_8);
            
            if (filename.isEmpty()) {
                log.warn("Empty filename in request: {}", requestPath);
                return ResponseEntity.notFound().build();
            }
            
            // Get upload directory path
            Path uploadPath = Paths.get(uploadDirectory).toAbsolutePath().normalize();
            Path file = uploadPath.resolve(filename).normalize();

            // Block path traversal (e.g. /uploads/..%2F..%2Fsecret)
            if (!file.startsWith(uploadPath)) {
                log.warn("Rejected file path outside upload directory: {}", requestPath);
                return ResponseEntity.notFound().build();
            }

            log.debug("Serving file from: {}", file.toAbsolutePath());
            
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                log.warn("File not found: {}", file.toAbsolutePath());
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            
            // Determine content type
            String contentType = Files.probeContentType(file);
            if (contentType == null) {
                // Try to guess from extension
                String lowerFilename = filename.toLowerCase();
                if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (lowerFilename.endsWith(".png")) {
                    contentType = "image/png";
                } else if (lowerFilename.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (lowerFilename.endsWith(".webp")) {
                    contentType = "image/webp";
                } else {
                    contentType = "application/octet-stream";
                }
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("Error serving file: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

