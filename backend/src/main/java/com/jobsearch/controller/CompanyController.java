package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.service.CompanyService;
import com.jobsearch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
@Tag(name = "公司管理", description = "公司相关接口")
public class CompanyController {
    
    private final CompanyService companyService;
    private final UserService userService;
    
    @PostMapping
    @Operation(summary = "创建公司", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<CompanyDTO>> createCompany(@Valid @RequestBody CompanyCreateRequest request) {
        User user = userService.getAuthenticatedUser();
        CompanyDTO company = companyService.createCompany(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("公司创建成功", company));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新公司信息", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<CompanyDTO>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyCreateRequest request) {
        User user = userService.getAuthenticatedUser();
        CompanyDTO company = companyService.updateCompany(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("公司信息更新成功", company));
    }
    
    @GetMapping("/public/{id}")
    @Operation(summary = "获取公司详情")
    public ResponseEntity<ApiResponse<CompanyDTO>> getCompanyById(@PathVariable Long id) {
        CompanyDTO company = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success(company));
    }
    
    @GetMapping("/me")
    @Operation(summary = "获取当前用户的公司", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<CompanyDTO>> getMyCompany() {
        User user = userService.getAuthenticatedUser();
        CompanyDTO company = companyService.getCompanyByOwner(user.getId());
        return ResponseEntity.ok(ApiResponse.success(company));
    }
    
    @GetMapping("/public")
    @Operation(summary = "获取公司列表")
    public ResponseEntity<ApiResponse<PageResponse<CompanyDTO>>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<CompanyDTO> companies = companyService.getAllCompanies(page, size);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @GetMapping("/public/search")
    @Operation(summary = "搜索公司")
    public ResponseEntity<ApiResponse<List<CompanyDTO>>> searchCompanies(@RequestParam String keyword) {
        List<CompanyDTO> companies = companyService.searchCompanies(keyword);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }
    
    @GetMapping("/public/industries")
    @Operation(summary = "获取所有行业")
    public ResponseEntity<ApiResponse<List<String>>> getAllIndustries() {
        List<String> industries = companyService.getAllIndustries();
        return ResponseEntity.ok(ApiResponse.success(industries));
    }
    
    @PutMapping("/{id}/verify")
    @Operation(summary = "认证公司（管理员）", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<?>> verifyCompany(@PathVariable Long id) {
        companyService.verifyCompany(id);
        return ResponseEntity.ok(ApiResponse.success("公司认证成功", null));
    }
}
