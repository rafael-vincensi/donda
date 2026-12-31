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
import java.util.UUID;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public UploadResult upload(MultipartFile file, String folder, UUID userId){
        validateImage(file);

        String normalizedFolder;
        if (folder == null || folder.isBlank()) {
            normalizedFolder = "avatars";
        } else {
            normalizedFolder = folder;
        }

        String publicId = normalizedFolder + "/user_" + userId;

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "asset_folder", normalizedFolder,
                            "resource_type", "image",
                            "overwrite", true,
                            "invalidate", true
                    )
            );
            return new UploadResult((String) result.get("secure_url"), (String) result.get("public_id"));

        } catch (IOException e) {
            throw new CloudinaryException("Failed to send image!", e);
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
