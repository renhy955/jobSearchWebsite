package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Company;
import com.jobsearch.entity.User;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.repository.CompanyRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {
    
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public CompanyDTO createCompany(CompanyCreateRequest request, Long userId) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", userId));
        
        Company company = Company.builder()
                .name(request.getName())
                .industry(request.getIndustry())
                .location(request.getLocation())
                .website(request.getWebsite())
                .logo(request.getLogo())
                .description(request.getDescription())
                .size(request.getSize())
                .foundedYear(request.getFoundedYear())
                .owner(owner)
                .isVerified(false)
                .build();
        
        company = companyRepository.save(company);
        return convertToDTO(company);
    }
    
    @Transactional
    public CompanyDTO updateCompany(Long companyId, CompanyCreateRequest request, Long userId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("公司", "ID", companyId));
        
        if (!company.getOwner().getId().equals(userId)) {
            throw new BadRequestException("您没有权限修改该公司信息");
        }
        
        company.setName(request.getName());
        company.setIndustry(request.getIndustry());
        company.setLocation(request.getLocation());
        company.setWebsite(request.getWebsite());
        company.setLogo(request.getLogo());
        company.setDescription(request.getDescription());
        company.setSize(request.getSize());
        company.setFoundedYear(request.getFoundedYear());
        
        company = companyRepository.save(company);
        return convertToDTO(company);
    }
    
    public CompanyDTO getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("公司", "ID", id));
        return convertToDTO(company);
    }
    
    public CompanyDTO getCompanyByOwner(Long userId) {
        return companyRepository.findByOwnerId(userId)
                .map(this::convertToDTO)
                .orElse(null);
    }
    
    public PageResponse<CompanyDTO> getAllCompanies(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Company> companyPage = companyRepository.findAll(pageable);
        
        List<CompanyDTO> companies = companyPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(companies, companyPage.getNumber(), companyPage.getSize(), companyPage.getTotalElements());
    }
    
    public List<CompanyDTO> searchCompanies(String keyword) {
        return companyRepository.searchByKeyword(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllIndustries() {
        return companyRepository.findAllIndustries();
    }
    
    @Transactional
    public void verifyCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("公司", "ID", companyId));
        company.setIsVerified(true);
        companyRepository.save(company);
    }
    
    private CompanyDTO convertToDTO(Company company) {
        return CompanyDTO.builder()
                .id(company.getId())
                .name(company.getName())
                .industry(company.getIndustry())
                .location(company.getLocation())
                .website(company.getWebsite())
                .logo(company.getLogo())
                .description(company.getDescription())
                .size(company.getSize())
                .foundedYear(company.getFoundedYear())
                .isVerified(company.getIsVerified())
                .createdAt(company.getCreatedAt())
                .build();
    }
}
