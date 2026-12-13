package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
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
import java.util.Map;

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
        applyRequest(developer, requestDTO);

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, CreateDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        developerRepository.findByEmail(requestDTO.getEmail())
                .filter(other -> !other.getDeveloperId().equals(developerId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Email already in use: " + requestDTO.getEmail());
                });

        developerRepository.findByPhoneNumber(requestDTO.getPhoneNumber())
                .filter(other -> !other.getDeveloperId().equals(developerId))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Phone number already in use: " + requestDTO.getPhoneNumber());
                });

        applyRequest(existing, requestDTO);
        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        if (updatedValues == null || updatedValues.isEmpty()) {
            throw new BadRequestException("Update payload must not be empty");
        }

        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + developerId));

        updatedValues.forEach((key, value) -> {
            switch (key) {
                case "name" -> existing.setName((String) value);
                case "email" -> {
                    String newEmail = (String) value;
                    developerRepository.findByEmail(newEmail)
                            .filter(other -> !other.getDeveloperId().equals(developerId))
                            .ifPresent(other -> {
                                throw new DuplicateResourceException("Email already in use: " + newEmail);
                            });
                    existing.setEmail(newEmail);
                }
                case "phoneNumber" -> {
                    String newPhone = (String) value;
                    developerRepository.findByPhoneNumber(newPhone)
                            .filter(other -> !other.getDeveloperId().equals(developerId))
                            .ifPresent(other -> {
                                throw new DuplicateResourceException("Phone number already in use: " + newPhone);
                            });
                    existing.setPhoneNumber(newPhone);
                }
                case "bio" -> existing.setBio((String) value);
                case "city" -> existing.setCity((String) value);
                case "yearsOfExperience" -> {
                    if (value instanceof Number num) {
                        existing.setYearsOfExperience(num.doubleValue());
                    } else {
                        throw new BadRequestException("yearsOfExperience must be a number");
                    }
                }
                case "gitHubUrl", "githubUrl" -> existing.setGithubInURL((String) value);
                case "linkedInUrl", "linkedinUrl" -> existing.setLinkedInURL((String) value);
                case "skills" -> {
                    if (value instanceof List<?> rawList) {
                        List<String> skillNames = rawList.stream().map(Object::toString).toList();
                        existing.setSkills(resolveSkills(skillNames));
                    } else {
                        throw new BadRequestException("skills must be a list of strings");
                    }
                }
                default -> throw new BadRequestException("Unsupported field for patch: " + key);
            }
        });

        Developer saved = developerRepository.save(existing);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id: " + developerId);
        }
        developerRepository.deleteById(developerId);
    }

    private void applyRequest(Developer developer, CreateDeveloperRequestDTO dto) {
        developer.setName(dto.getName());
        developer.setEmail(dto.getEmail());
        developer.setPhoneNumber(dto.getPhoneNumber());
        developer.setBio(dto.getBio());
        developer.setCity(dto.getCity());
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setGithubInURL(dto.getGitHubUrl());
        developer.setLinkedInURL(dto.getLinkedInUrl());
        developer.setSkills(resolveSkills(dto.getSkills()));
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
