package com.snloc.service;

import com.snloc.entity.Experience;
import com.snloc.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ExperienceService {
    List<Experience> getAll();
    Experience getById(Long id);
    Experience save(Experience experience, MultipartFile image, User hote);
    void delete(Long id);
    List<Experience> getByHote(User hote);

    void update(Long id, Experience form, MultipartFile image);


}
