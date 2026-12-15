package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill, String city) {
        List<Developer> matches = (city == null || city.isBlank())
                ? developerRepository.findDevelopersBySkill(skill)
                : developerRepository.findDevelopersBySkillAndCity(skill, city);

        return matches.stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        if (developerRepository.existsByEmailOrPhoneNumber(requestDTO.getEmail(), requestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer already exists with the same email or phone number");
        }

        Developer developer = new Developer();
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setSkills(resolveSkills(requestDTO.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        ensureUniqueEmailAndPhone(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber());

        existing.setName(requestDTO.getName());
        existing.setEmail(requestDTO.getEmail());
        existing.setPhoneNumber(requestDTO.getPhoneNumber());
        existing.setBio(requestDTO.getBio());
        existing.setCity(requestDTO.getCity());
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setGithubInURL(requestDTO.getGitHubUrl());
        existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        existing.setSkills(resolveSkills(requestDTO.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(existing));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BadRequestException("Update payload must not be empty");
        }

        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        if (requestDTO.getEmail() != null) {
            developerRepository.findByEmail(requestDTO.getEmail())
                    .filter(other -> !other.getDeveloperId().equals(developerId))
                    .ifPresent(other -> {
                        throw new DuplicateResourceException("Email already in use: " + requestDTO.getEmail());
                    });
            existing.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            developerRepository.findByPhoneNumber(requestDTO.getPhoneNumber())
                    .filter(other -> !other.getDeveloperId().equals(developerId))
                    .ifPresent(other -> {
                        throw new DuplicateResourceException("Phone number already in use: " + requestDTO.getPhoneNumber());
                    });
            existing.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getName() != null) {
            existing.setName(requestDTO.getName());
        }
        if (requestDTO.getBio() != null) {
            existing.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            existing.setCity(requestDTO.getCity());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            existing.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getSkills() != null) {
            existing.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        return DeveloperResponseDTO.from(developerRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        developerRepository.deleteById(developerId);
    }

    private void ensureUniqueEmailAndPhone(Long developerId, String email, String phoneNumber) {
        developerRepository.findByEmail(email)
                .filter(other -> !other.getDeveloperId().equals(developerId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Email already in use: " + email);
                });

        developerRepository.findByPhoneNumber(phoneNumber)
                .filter(other -> !other.getDeveloperId().equals(developerId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Phone number already in use: " + phoneNumber);
                });
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return List.of();
        }

        List<Skill> resolved = new ArrayList<>();
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            if (!resolved.contains(skill)) {
                resolved.add(skill);
            }
        }
        return resolved;
    }
}
