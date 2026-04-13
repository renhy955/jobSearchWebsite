package com.jobsearch.service;

import com.jobsearch.entity.Company;
import com.jobsearch.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    public List<Company> getCompaniesByEmployerId(Long employerId) {
        return companyRepository.findByEmployerId(employerId);
    }

    public Company createCompany(Company company) {
        return companyRepository.save(company);
    }

    public Company updateCompany(Long id, Company companyDetails) {
        return companyRepository.findById(id)
                .map(company -> {
                    company.setName(companyDetails.getName());
                    company.setDescription(companyDetails.getDescription());
                    company.setIndustry(companyDetails.getIndustry());
                    company.setSize(companyDetails.getSize());
                    company.setLocation(companyDetails.getLocation());
                    company.setWebsite(companyDetails.getWebsite());
                    company.setLogo(companyDetails.getLogo());
                    return companyRepository.save(company);
                })
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));
    }

    public void deleteCompany(Long id) {
        companyRepository.deleteById(id);
    }
}