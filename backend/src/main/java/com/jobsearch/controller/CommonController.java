package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.service.CommonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "通用数据", description = "技能、类别等通用数据接口")
public class CommonController {
    
    private final CommonService commonService;
    
    @GetMapping("/skills")
    @Operation(summary = "获取所有技能")
    public ResponseEntity<ApiResponse<List<SkillDTO>>> getAllSkills() {
        List<SkillDTO> skills = commonService.getAllSkills();
        return ResponseEntity.ok(ApiResponse.success(skills));
    }
    
    @GetMapping("/skills/search")
    @Operation(summary = "搜索技能")
    public ResponseEntity<ApiResponse<List<SkillDTO>>> searchSkills(@RequestParam String keyword) {
        List<SkillDTO> skills = commonService.searchSkills(keyword);
        return ResponseEntity.ok(ApiResponse.success(skills));
    }
    
    @GetMapping("/skills/categories")
    @Operation(summary = "获取技能分类")
    public ResponseEntity<ApiResponse<List<String>>> getSkillCategories() {
        List<String> categories = commonService.getAllSkillCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @PostMapping("/skills")
    @Operation(summary = "创建技能", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<SkillDTO>> createSkill(@RequestBody Map<String, String> request) {
        SkillDTO skill = commonService.createSkill(request.get("name"), request.get("category"));
        return ResponseEntity.ok(ApiResponse.success("技能创建成功", skill));
    }
    
    @GetMapping("/categories")
    @Operation(summary = "获取所有职位类别")
    public ResponseEntity<ApiResponse<List<JobCategoryDTO>>> getAllCategories() {
        List<JobCategoryDTO> categories = commonService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @GetMapping("/categories/root")
    @Operation(summary = "获取根类别")
    public ResponseEntity<ApiResponse<List<JobCategoryDTO>>> getRootCategories() {
        List<JobCategoryDTO> categories = commonService.getRootCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @GetMapping("/categories/{parentId}/children")
    @Operation(summary = "获取子类别")
    public ResponseEntity<ApiResponse<List<JobCategoryDTO>>> getSubCategories(@PathVariable Long parentId) {
        List<JobCategoryDTO> categories = commonService.getSubCategories(parentId);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
    
    @PostMapping("/categories")
    @Operation(summary = "创建职位类别", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<JobCategoryDTO>> createCategory(@RequestBody Map<String, Object> request) {
        JobCategoryDTO category = commonService.createCategory(
                (String) request.get("name"),
                (String) request.get("description"),
                (String) request.get("icon"),
                request.get("parentId") != null ? ((Number) request.get("parentId")).longValue() : null,
                request.get("sortOrder") != null ? ((Number) request.get("sortOrder")).intValue() : 0
        );
        return ResponseEntity.ok(ApiResponse.success("类别创建成功", category));
    }
}
