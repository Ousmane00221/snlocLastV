package com.snloc.serviceImpl;

import com.snloc.entity.Experience;
import com.snloc.entity.User;
import com.snloc.repository.ExperienceRepository;
import com.snloc.service.ExperienceService;
import com.snloc.service.CloudinaryService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final CloudinaryService cloudinaryService;

    public ExperienceServiceImpl(ExperienceRepository experienceRepository, CloudinaryService cloudinaryService) {
        this.experienceRepository = experienceRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Override
    public List<Experience> getAll() {
        return experienceRepository.findAll();
    }

    @Override
    public Experience getById(Long id) {
        return experienceRepository.findById(id).orElse(null);
    }

    @Override
    public Experience save(Experience experience, MultipartFile image, User hote) {
        if (image != null && !image.isEmpty()) {
            String imageUrl = cloudinaryService.upload(image);
            experience.setImageUrl(imageUrl);
        }
        experience.setHote(hote);
        return experienceRepository.save(experience);
    }

    @Override
    public void delete(Long id) {
        Experience experience = experienceRepository.findById(id).orElse(null);
        if (experience != null && experience.getImageUrl() != null) {
            String publicId = cloudinaryService.extractPublicId(experience.getImageUrl());
            cloudinaryService.delete(publicId);
        }
        experienceRepository.deleteById(id);
    }


    @Override
    public List<Experience> getByHote(User hote) {
        return experienceRepository.findByHote(hote);
    }

	@Override
	public void update(Long id, Experience form, MultipartFile image) {
		// TODO Auto-generated method stub
		
	}
}
