package com.jobsearch.service;

import com.jobsearch.dto.EmployerProfileDTO;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.entity.EmployerProfile;
import com.jobsearch.entity.User;
import com.jobsearch.repository.EmployerProfileRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 雇主资料服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployerProfileService {

    private final EmployerProfileRepository profileRepository;
    private final UserRepository userRepository;

    /**
     * 获取雇主资料
     */
    public EmployerProfileDTO.Response getProfile(Long userId) {
        EmployerProfile profile = profileRepository.findByUserId(userId)
                .orElse(null);

        if (profile == null) {
            return null;
        }

        return convertToResponse(profile);
    }

    /**
     * 创建或更新雇主资料
     */
    @Transactional
    public EmployerProfileDTO.Response saveProfile(Long userId, EmployerProfileDTO.Request request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        EmployerProfile profile = profileRepository.findByUserId(userId)
                .orElse(null);

        if (profile == null) {
            profile = new EmployerProfile();
            profile.setUser(user);
            profile.setVerificationStatus(EmployerProfile.VerificationStatus.PENDING);
        }

        // 更新字段
        if (request.getCompanyName() != null) profile.setCompanyName(request.getCompanyName());
        if (request.getCompanySize() != null) profile.setCompanySize(request.getCompanySize());
        if (request.getIndustry() != null) profile.setIndustry(request.getIndustry());
        if (request.getCompanyType() != null) profile.setCompanyType(request.getCompanyType());
        if (request.getCompanyLogo() != null) profile.setCompanyLogo(request.getCompanyLogo());
        if (request.getWebsite() != null) profile.setWebsite(request.getWebsite());
        if (request.getLocation() != null) profile.setLocation(request.getLocation());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getCompanyDescription() != null) profile.setCompanyDescription(request.getCompanyDescription());
        if (request.getContactName() != null) profile.setContactName(request.getContactName());
        if (request.getContactPhone() != null) profile.setContactPhone(request.getContactPhone());
        if (request.getContactEmail() != null) profile.setContactEmail(request.getContactEmail());
        if (request.getBusinessLicense() != null) profile.setBusinessLicense(request.getBusinessLicense());

        EmployerProfile savedProfile = profileRepository.save(profile);
        log.info("雇主资料保存成功: userId={}", userId);

        return convertToResponse(savedProfile);
    }

    /**
     * 获取企业列表
     */
    public PageResponse<EmployerProfileDTO.Response> getCompanyList(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<EmployerProfile> profilePage;

        if (keyword != null && !keyword.isEmpty()) {
            profilePage = profileRepository.searchByCompanyName(keyword, pageable);
        } else {
            profilePage = profileRepository.findAll(pageable);
        }

        return PageResponse.of(
                profilePage.getContent().stream()
                        .map(this::convertToResponse)
                        .toList(),
                profilePage.getNumber(),
                profilePage.getSize(),
                profilePage.getTotalElements()
        );
    }

    /**
     * 获取企业详情
     */
    public EmployerProfileDTO.Response getCompanyDetail(Long profileId) {
        EmployerProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("企业不存在"));
        return convertToResponse(profile);
    }

    /**
     * 更新企业认证状态（管理员）
     */
    @Transactional
    public void updateVerificationStatus(Long profileId, String status) {
        EmployerProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("企业不存在"));

        profile.setVerificationStatus(EmployerProfile.VerificationStatus.valueOf(status));
        profileRepository.save(profile);
        log.info("企业认证状态更新成功: companyName={}, status={}", profile.getCompanyName(), status);
    }

    /**
     * 转换为Response DTO
     */
    private EmployerProfileDTO.Response convertToResponse(EmployerProfile profile) {
        return EmployerProfileDTO.Response.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .companyName(profile.getCompanyName())
                .companySize(profile.getCompanySize())
                .industry(profile.getIndustry())
                .companyType(profile.getCompanyType())
                .companyLogo(profile.getCompanyLogo())
                .website(profile.getWebsite())
                .location(profile.getLocation())
                .address(profile.getAddress())
                .companyDescription(profile.getCompanyDescription())
                .contactName(profile.getContactName())
                .contactPhone(profile.getContactPhone())
                .contactEmail(profile.getContactEmail())
                .businessLicense(profile.getBusinessLicense())
                .verificationStatus(profile.getVerificationStatus().name())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    // ==================== 管理员功能 ====================

    public long countPendingVerifications() {
        return profileRepository.countByVerificationStatus(EmployerProfile.VerificationStatus.PENDING);
    }

    public Page<EmployerProfile> findAllForAdmin(int page, int size, String status, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // 简化处理
        return profileRepository.findAll(pageable);
    }

    @Transactional
    public void verifyByAdmin(Long id, String status) {
        EmployerProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("企业不存在"));
        profile.setVerificationStatus(EmployerProfile.VerificationStatus.valueOf(status));
        profileRepository.save(profile);
    }
}
