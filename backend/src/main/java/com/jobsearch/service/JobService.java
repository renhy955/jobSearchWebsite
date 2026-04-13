package com.jobsearch.service;

import com.jobsearch.entity.Job;
import com.jobsearch.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 职位服务类
 * 提供职位的CRUD操作和搜索筛选功能
 * 支持多条件组合搜索和分页查询
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    /**
     * 获取所有活跃的职位（分页）
     * 按创建时间倒序排列
     *
     * @param page 页码，从0开始
     * @param size 每页大小
     * @return 职位分页结果
     */
    public Page<Job> getAllActiveJobs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return jobRepository.findByStatus(Job.JobStatus.ACTIVE, pageable);
    }

    /**
     * 多条件搜索职位
     * 支持关键词、地点、行业、工作类型筛选
     * 搜索范围包含职位标题和描述
     *
     * @param keyword  搜索关键词
     * @param location 工作地点
     * @param industry 行业
     * @param jobType  工作类型
     * @param page     页码
     * @param size     每页大小
     * @return 符合条件的职位分页结果
     */
    public Page<Job> searchJobs(String keyword, String location, String industry,
                                 Job.JobType jobType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return jobRepository.searchJobs(keyword, location, industry, jobType, pageable);
    }

    /**
     * 根据ID获取职位详情
     * 获取时自动增加浏览次数
     *
     * @param id 职位ID
     * @return 职位详情Optional
     */
    public Optional<Job> getJobById(Long id) {
        Optional<Job> jobOpt = jobRepository.findById(id);
        jobOpt.ifPresent(job -> {
            job.setViewsCount(job.getViewsCount() + 1);
            jobRepository.save(job);
        });
        return jobOpt;
    }

    /**
     * 创建新职位
     *
     * @param job 职位对象
     * @return 创建后的职位对象
     */
    public Job createJob(Job job) {
        return jobRepository.save(job);
    }

    /**
     * 更新职位信息
     *
     * @param id         职位ID
     * @param jobDetails 新的职位信息
     * @return 更新后的职位对象
     * @throws RuntimeException 如果职位不存在则抛出异常
     */
    public Job updateJob(Long id, Job jobDetails) {
        return jobRepository.findById(id)
                .map(job -> {
                    job.setTitle(jobDetails.getTitle());
                    job.setDescription(jobDetails.getDescription());
                    job.setRequirements(jobDetails.getRequirements());
                    job.setBenefits(jobDetails.getBenefits());
                    job.setLocation(jobDetails.getLocation());
                    job.setIndustry(jobDetails.getIndustry());
                    job.setJobType(jobDetails.getJobType());
                    job.setSalaryMin(jobDetails.getSalaryMin());
                    job.setSalaryMax(jobDetails.getSalaryMax());
                    job.setExperienceLevel(jobDetails.getExperienceLevel());
                    job.setStatus(jobDetails.getStatus());
                    return jobRepository.save(job);
                })
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
    }

    /**
     * 删除职位
     *
     * @param id 职位ID
     */
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }

    /**
     * 根据公司ID获取该公司发布的所有职位
     *
     * @param companyId 公司ID
     * @return 职位列表
     */
    public List<Job> getJobsByCompanyId(Long companyId) {
        return jobRepository.findByCompanyId(companyId);
    }

    /**
     * 获取所有行业列表（去重）
     * 用于前端筛选器
     *
     * @return 行业列表
     */
    public List<String> getAllIndustries() {
        return jobRepository.findAllIndustries();
    }

    /**
     * 获取所有地点列表（去重）
     * 用于前端筛选器
     *
     * @return 地点列表
     */
    public List<String> getAllLocations() {
        return jobRepository.findAllLocations();
    }
}