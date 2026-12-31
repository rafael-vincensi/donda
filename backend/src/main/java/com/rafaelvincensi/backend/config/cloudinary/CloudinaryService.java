package com.rafaelvincensi.backend.config.cloudinary;

import com.cloudinary.Cloudinary;
import com.rafaelvincensi.backend.exception.InvalidFormatImageException;
import com.rafaelvincensi.backend.exception.InvalidImageException;
import org.springframework.web.multipart.MultipartFile;

public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public void validateImage(MultipartFile file){
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("File cannot be empty!");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new InvalidFormatImageException("File must be an image!");
        }
    }

}
