package com.snloc.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.snloc.entity.Hote;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

@Service
public class FileStorageService {

    private static final String UPLOAD_DIR = "uploads/cahiers/";

    public void store(MultipartFile file, Optional<Hote> client) {
        try {
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();
            String filename = "cahier_" + client.get() + "_" + System.currentTimeMillis() + ".pdf";
            File dest = new File(dir, filename);
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'upload", e);
        }
    }
    
}
