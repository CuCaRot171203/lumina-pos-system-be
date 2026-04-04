package com.pos_system.core.services.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/**
 * Cloudinary image service
 * 
 * @author TungNT
 * @since 28/03/2026
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class CloudinaryImageService {

    private final Cloudinary cloudinary;

    /**
     * Phương thức upload ảnh sản phẩm
     * 
     * @param file MultipartFile
     * @return String URL of the uploaded image
     */
    public String uploadProductImage(MultipartFile file) {

        // Kiểm tra file ảnh có tồn tại không
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        // Upload ảnh sản phẩm
        try {

            // Upload ảnh sản phẩm
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "pos/products", "resource_type", "auto"));

            // Lấy URL ảnh từ kết quả upload
            Object url = result.get("secure_url");

            // Kiểm tra URL ảnh có tồn tại không
            if (url == null) {
                throw new IllegalStateException("Cloudinary response missing secure_url");
            }
            return url.toString();
        } catch (IOException e) {
            // Nếu có lỗi thì throw lỗi
            throw new UncheckedIOException(e);
        }
    }
}
