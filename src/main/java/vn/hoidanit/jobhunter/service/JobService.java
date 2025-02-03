package vn.hoidanit.jobhunter.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.turkraft.springfilter.builder.FilterBuilder;
import com.turkraft.springfilter.converter.FilterSpecificationConverter;

import vn.hoidanit.jobhunter.domain.Company;
import vn.hoidanit.jobhunter.domain.Job;
import vn.hoidanit.jobhunter.domain.Skill;
import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResCreateJobDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResUpdateJobDTO;
import vn.hoidanit.jobhunter.repository.CompanyRepository;
import vn.hoidanit.jobhunter.repository.JobRepository;
import vn.hoidanit.jobhunter.repository.SkillRepository;
import vn.hoidanit.jobhunter.repository.UserRepository;
import vn.hoidanit.jobhunter.util.SecurityUtil;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    private final FilterBuilder filterBuilder;
    private final FilterSpecificationConverter filterSpecificationConverter;

    public JobService(JobRepository jobRepository, SkillRepository skillRepository, CompanyRepository companyRepository,
            UserRepository userRepository, FilterBuilder filterBuilder,
            FilterSpecificationConverter filterSpecificationConverter) {
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.filterBuilder = filterBuilder;
        this.filterSpecificationConverter = filterSpecificationConverter;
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

            List<Skill> skills = this.skillRepository.findAllById(reqIds);
            job.setSkills(skills);
        }

        // check company
        if (job.getCompany() != null) {
            Optional<Company> companyOptional = this.companyRepository.findById(job.getCompany().getId());
            if (companyOptional.isPresent()) {
                job.setCompany(companyOptional.get());
            }
        }

        return this.jobRepository.save(job);
    }

    public Job handleUpdateJob(Job job, Job jobInDB) {
        // check skills
        if (job.getSkills() != null) {
            List<Long> reqIds = job.getSkills()
                    .stream().map(item -> item.getId())
                    .collect(Collectors.toList());

            List<Skill> skills = this.skillRepository.findAllById(reqIds);
            jobInDB.setSkills(skills);
        }

        // check company
        if (job.getCompany() != null) {
            Optional<Company> companyOptional = this.companyRepository.findById(job.getCompany().getId());
            if (companyOptional.isPresent()) {
                jobInDB.setCompany(companyOptional.get());
            }
        }

        // save
        Job existedJob = this.fetchJobById(job.getId());
        if (existedJob != null) {
            jobInDB.setName(job.getName());
            jobInDB.setLocation(job.getLocation());
            jobInDB.setSalary(job.getSalary());
            jobInDB.setLevel(job.getLevel());
            jobInDB.setDescription(job.getDescription());
            jobInDB.setStartDate(job.getStartDate());
            jobInDB.setEndDate(job.getEndDate());
            jobInDB.setActive(job.isActive());
            jobInDB.setSkills(job.getSkills());

            existedJob = this.jobRepository.save(jobInDB);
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

    public ResultPaginationDTO fetchJobsByUserCompany(
            Specification<Job> spec,
            Pageable pageable) {
        Long companyId = null;
        String email = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        User currentUser = this.userRepository.findByEmail(email);
        if (currentUser != null) {
            Company userCompany = currentUser.getCompany();
            if (userCompany != null) {
                companyId = userCompany.getId();
            }
        }

        Specification<Job> companyInSpec = filterSpecificationConverter.convert(filterBuilder.field("company")
                .in(filterBuilder.input(companyId)).get());

        Specification<Job> finalSpec = companyInSpec.and(spec);
        ResultPaginationDTO jobs = this.fetchAllJobs(finalSpec, pageable);

        return jobs;
    }

    public ResultPaginationDTO fetchJobsByCompanyId(
            Long id,
            Specification<Job> spec,
            Pageable pageable) {

        Specification<Job> companyInSpec = filterSpecificationConverter.convert(filterBuilder.field("company")
                .in(filterBuilder.input(id)).get());

        Specification<Job> finalSpec = companyInSpec.and(spec);
        ResultPaginationDTO jobs = this.fetchAllJobs(finalSpec, pageable);

        return jobs;
    }

}
