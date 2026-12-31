package com.rafaelvincensi.backend.config.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.rafaelvincensi.backend.exception.CloudinaryException;
import com.rafaelvincensi.backend.exception.InvalidFormatImageException;
import com.rafaelvincensi.backend.exception.InvalidImageException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public UploadResult upload(MultipartFile file, String folder){
        validateImage(file);

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "asset_folder", folder,
                            "resource_type", "image"
                    )
            );
            return new UploadResult((String) result.get("secure_url"), (String) result.get("public_id"));

        } catch (IOException e) {
            throw new CloudinaryException("Failed to send image!", e);
        }
    }

    public void deleteImage(String publicId){
        if (publicId == null || publicId.isBlank()){
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            throw new CloudinaryException("Failed to delete image!", e);
        }
    }

    private void validateImage(MultipartFile file){
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("File cannot be empty!");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFormatImageException("File must be an image!");
        }
    }
}
