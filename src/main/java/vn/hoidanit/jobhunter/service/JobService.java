package vn.hoidanit.jobhunter.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.hoidanit.jobhunter.domain.Job;
import vn.hoidanit.jobhunter.domain.Skill;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResCreateJobDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResUpdateJobDTO;
import vn.hoidanit.jobhunter.repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final SkillService skillService;

    public JobService(JobRepository jobRepository, SkillService skillService) {
        this.jobRepository = jobRepository;
        this.skillService = skillService;
    }

    public ResultPaginationDTO fetchAllJobs(Specification<Job> spec, Pageable pageable) {
        Page<Job> pageJob = this.jobRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageJob.getTotalPages());
        meta.setTotal(pageJob.getTotalElements());

        rs.setMeta(meta);
        rs.setResult(pageJob.getContent());

        return rs;
    }

    public Job fetchJobById(long id) {
        Optional<Job> jobOptional = this.jobRepository.findById(id);
        if (jobOptional.isPresent()) {
            return jobOptional.get();
        }
        return null;
    }

    public Job handleCreateJob(Job job) {
        // check skills
        if (job.getSkills() != null) {
            List<Long> reqIds = job.getSkills()
                    .stream().map(item -> item.getId())
                    .collect(Collectors.toList());

            List<Skill> skills = this.skillService.fetchAllSkillById(reqIds);
            job.setSkills(skills);
        }

        return this.jobRepository.save(job);
    }

    public Job handleUpdateJob(Job job) {
        // check skills
        if (job.getSkills() != null) {
            List<Long> reqIds = job.getSkills()
                    .stream().map(item -> item.getId())
                    .collect(Collectors.toList());

            List<Skill> skills = this.skillService.fetchAllSkillById(reqIds);
            job.setSkills(skills);
        }

        // save
        Job existedJob = this.fetchJobById(job.getId());
        if (existedJob != null) {
            existedJob.setName(job.getName());
            existedJob.setLocation(job.getLocation());
            existedJob.setSalary(job.getSalary());
            existedJob.setLevel(job.getLevel());
            existedJob.setDescription(job.getDescription());
            existedJob.setStartDate(job.getStartDate());
            existedJob.setEndDate(job.getEndDate());
            existedJob.setActive(job.isActive());
            existedJob.setSkills(job.getSkills());

            existedJob = this.jobRepository.save(existedJob);
        }

        return existedJob;
    }

    public void deleteJob(long id) {
        this.jobRepository.deleteById(id);
    }

    public ResCreateJobDTO convertToResCreateJobDTO(Job job) {
        ResCreateJobDTO res = new ResCreateJobDTO(
                job.getId(),
                job.getName(),
                job.getLocation(),
                job.getSalary(),
                job.getQuantity(),
                job.getLevel(),
                job.getDescription(),
                job.getStartDate(),
                job.getEndDate(),
                job.isActive(),
                job.getCreatedAt(),
                new ArrayList<ResCreateJobDTO.SkillCompany>());

        if (job.getSkills() != null) {
            List<ResCreateJobDTO.SkillCompany> list = job.getSkills()
                    .stream().map(item -> new ResCreateJobDTO.SkillCompany(
                            item.getName()))
                    .collect(Collectors.toList());
            res.setSkills(list);
        }

        return res;
    }

    public ResUpdateJobDTO convertToResUpdateJobDTO(Job job) {
        ResUpdateJobDTO res = new ResUpdateJobDTO(
                job.getId(),
                job.getName(),
                job.getLocation(),
                job.getSalary(),
                job.getQuantity(),
                job.getLevel(),
                job.getDescription(),
                job.getStartDate(),
                job.getEndDate(),
                job.isActive(),
                job.getUpdatedAt(),
                new ArrayList<>());

        if (job.getSkills() != null) {
            List<ResUpdateJobDTO.SkillCompany> list = job.getSkills()
                    .stream().map(item -> new ResUpdateJobDTO.SkillCompany(
                            item.getName()))
                    .collect(Collectors.toList());
            res.setSkills(list);
        }
        return res;
    }

    // public ResJobDTO convertToResJobDTO(Job job) {
    // ResJobDTO res = new ResJobDTO();
    // res.setId(job.getId());
    // res.setName(job.getName());
    // res.setCreatedAt(job.getCreatedAt());
    // res.setUpdatedAt(job.getUpdatedAt());
    // return res;
    // }

}
