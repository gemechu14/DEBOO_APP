package com.dxvalley.crowdfunding.fileUploadManager;

// Cloudinary imports - commented out for local file storage
// import com.cloudinary.Cloudinary;
// import com.cloudinary.utils.ObjectUtils;
import com.dxvalley.crowdfunding.exception.customException.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
// import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadServiceImpl implements FileUploadService {
    // Cloudinary config - commented out for local file storage
    // private final Cloudinary cloudinaryConfig;
    
    @Value("${file.upload.directory:upload}")
    private String uploadDirectory;
    
    @Value("${file.upload.base-url:}")
    private String baseUrl;

    public String uploadFile(MultipartFile multipartFile) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDirectory);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath.toAbsolutePath());
            }
            
            // Generate unique filename to avoid conflicts
            String originalFilename = multipartFile.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                originalFilename = "file_" + System.currentTimeMillis();
            }
            
            // Replace spaces and URL-unsafe characters so the file URL works as-is
            originalFilename = Paths.get(originalFilename).getFileName().toString()
                    .replaceAll("[^A-Za-z0-9._-]", "_");

            // Add timestamp to filename to ensure uniqueness
            String fileName = System.currentTimeMillis() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(fileName);
            
            // Save file to upload directory
            Files.copy(multipartFile.getInputStream(), filePath);
            
            // Build file URL path
            String filePathUrl = "/uploads/" + fileName;
            
            // Prepend base URL if configured
            String fileUrl = (baseUrl != null && !baseUrl.isEmpty()) 
                ? baseUrl + filePathUrl 
                : filePathUrl;
            
            log.info("File uploaded successfully: {}", fileUrl);
            
            return fileUrl;
            
            // Cloudinary implementation - commented out
            /*
            File uploadedFile = null;
            try {
                uploadedFile = this.convertMultiPartToFile(multipartFile);
                Map uploadResult = this.cloudinaryConfig.uploader().upload(uploadedFile, ObjectUtils.emptyMap());
                return uploadResult.get("url").toString();
            } finally {
                // Clean up temporary file after upload
                if (uploadedFile != null && uploadedFile.exists()) {
                    boolean deleted = uploadedFile.delete();
                    if (!deleted) {
                        log.warn("Failed to delete temporary file: {}", uploadedFile.getAbsolutePath());
                    }
                }
            }
            */
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
            log.error("An error occurred in {}.{} while uploading the file. Details: {}", new Object[]{this.getClass().getSimpleName(), "uploadFile", ex.getMessage()});
            throw new BadRequestException("Failed to upload file: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
            log.error("An error occurred in {}.{} while uploading the file. Details: {}", new Object[]{this.getClass().getSimpleName(), "uploadFile", ex.getMessage()});
            throw new RuntimeException("An internal server error occurred during file upload!");
        }
    }

    public List<String> uploadFiles(List<MultipartFile> files) {
        if (files != null && !files.isEmpty()) {
            List<String> uploadedFiles = new ArrayList();
            Iterator iterator = files.iterator();

            while (iterator.hasNext()) {
                MultipartFile file = (MultipartFile) iterator.next();
                String publicId = this.uploadFile(file);
                uploadedFiles.add(publicId);
            }

            return uploadedFiles;
        } else {
            throw new BadRequestException("The files list must not be null or empty");
        }
    }
    
    public void deleteFile(String fileUrl) {
        try {
            // Extract filename from URL (format: /uploads/filename or https://domain/uploads/filename)
            if (fileUrl == null || fileUrl.isEmpty()) {
                log.warn("File URL is null or empty, cannot delete file");
                return;
            }
            
            // Extract filename from URL - handle both full URL and path-only
            String fileName;
            if (fileUrl.contains("/uploads/")) {
                // Extract filename from either full URL or path
                int uploadsIndex = fileUrl.indexOf("/uploads/");
                fileName = fileUrl.substring(uploadsIndex + "/uploads/".length());
            } else if (fileUrl.startsWith("/uploads/")) {
                // Path-only format
                fileName = fileUrl.substring("/uploads/".length());
            } else {
                log.info("File URL is not a local file (might be external URL), skipping deletion: {}", fileUrl);
                return;
            }
            
            if (fileName.isEmpty()) {
                log.warn("Cannot extract filename from URL: {}", fileUrl);
                return;
            }
            
            // Build file path
            Path uploadPath = Paths.get(uploadDirectory);
            Path filePath = uploadPath.resolve(fileName);
            
            // Delete file if it exists
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("File deleted successfully: {}", filePath.toAbsolutePath());
            } else {
                log.warn("File not found for deletion: {}", filePath.toAbsolutePath());
            }
        } catch (IOException ex) {
            log.error("An error occurred while deleting file: {}. Details: {}", fileUrl, ex.getMessage());
            // Don't throw exception - file deletion failure shouldn't break the flow
        } catch (Exception ex) {
            log.error("An unexpected error occurred while deleting file: {}. Details: {}", fileUrl, ex.getMessage());
        }
    }

    // Cloudinary helper method - commented out for local file storage
    /*
    private File convertMultiPartToFile(MultipartFile file) throws IOException {
        // Use system temp directory instead of current directory
        String tempDir = System.getProperty("java.io.tmpdir");
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            fileName = "upload_" + System.currentTimeMillis();
        }
        File convFile = new File(tempDir, fileName);
        FileOutputStream fos = new FileOutputStream(convFile);

        try {
            fos.write(file.getBytes());
        } catch (Throwable throwable) {
            try {
                fos.close();
            } catch (Throwable var6) {
                throwable.addSuppressed(var6);
            }

            throw throwable;
        }

        fos.close();
        return convFile;
    }
    */
}
