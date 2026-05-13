package com.snloc.service;

import com.snloc.entity.Image;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

public interface ImageService {
    List<Image> findAll();
    Optional<Image> findById(Long id);
    Image save(Image image);
    void deleteById(Long id);
    Map uploadImage(MultipartFile file) throws IOException;

}
