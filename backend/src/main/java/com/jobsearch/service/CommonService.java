package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Skill;
import com.jobsearch.entity.JobCategory;
import com.jobsearch.repository.SkillRepository;
import com.jobsearch.repository.JobCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommonService {
    
    private final SkillRepository skillRepository;
    private final JobCategoryRepository categoryRepository;
    
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(this::convertSkillToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SkillDTO> searchSkills(String keyword) {
        return skillRepository.searchByKeyword(keyword).stream()
                .map(this::convertSkillToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllSkillCategories() {
        return skillRepository.findAllCategories();
    }
    
    @Transactional
    public SkillDTO createSkill(String name, String category) {
        if (skillRepository.findByNameIgnoreCase(name).isPresent()) {
            throw new RuntimeException("技能已存在: " + name);
        }
        
        Skill skill = Skill.builder()
                .name(name)
                .category(category)
                .build();
        
        skill = skillRepository.save(skill);
        return convertSkillToDTO(skill);
    }
    
    public List<JobCategoryDTO> getAllCategories() {
        return categoryRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
                .map(this::convertCategoryToDTO)
                .collect(Collectors.toList());
    }
    
    public List<JobCategoryDTO> getRootCategories() {
        return categoryRepository.findByParentIdIsNull().stream()
                .map(this::convertCategoryToDTO)
                .collect(Collectors.toList());
    }
    
    public List<JobCategoryDTO> getSubCategories(Long parentId) {
        return categoryRepository.findByParentId(parentId).stream()
                .map(this::convertCategoryToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public JobCategoryDTO createCategory(String name, String description, String icon, Long parentId, Integer sortOrder) {
        JobCategory category = JobCategory.builder()
                .name(name)
                .description(description)
                .icon(icon)
                .parentId(parentId)
                .sortOrder(sortOrder != null ? sortOrder : 0)
                .isActive(true)
                .build();
        
        category = categoryRepository.save(category);
        return convertCategoryToDTO(category);
    }
    
    private SkillDTO convertSkillToDTO(Skill skill) {
        return SkillDTO.builder()
                .id(skill.getId())
                .name(skill.getName())
                .category(skill.getCategory())
                .build();
    }
    
    private JobCategoryDTO convertCategoryToDTO(JobCategory category) {
        return JobCategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .icon(category.getIcon())
                .parentId(category.getParentId())
                .sortOrder(category.getSortOrder())
                .isActive(category.getIsActive())
                .build();
    }
}
