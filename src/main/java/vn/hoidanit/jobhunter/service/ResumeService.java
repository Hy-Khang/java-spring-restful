package vn.hoidanit.jobhunter.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.turkraft.springfilter.builder.FilterBuilder;
import com.turkraft.springfilter.converter.FilterSpecification;
import com.turkraft.springfilter.converter.FilterSpecificationConverter;
import com.turkraft.springfilter.parser.FilterParser;
import com.turkraft.springfilter.parser.node.FilterNode;

import vn.hoidanit.jobhunter.domain.Company;
import vn.hoidanit.jobhunter.domain.Job;
import vn.hoidanit.jobhunter.domain.Resume;
import vn.hoidanit.jobhunter.domain.Skill;
import vn.hoidanit.jobhunter.domain.User;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.email.ResEmailJob;
import vn.hoidanit.jobhunter.domain.response.resume.ResCreateResumeDTO;
import vn.hoidanit.jobhunter.domain.response.resume.ResResumeDTO;
import vn.hoidanit.jobhunter.domain.response.resume.ResUpdateResumeDTO;
import vn.hoidanit.jobhunter.repository.JobRepository;
import vn.hoidanit.jobhunter.repository.ResumeRepository;
import vn.hoidanit.jobhunter.repository.UserRepository;
import vn.hoidanit.jobhunter.util.SecurityUtil;
import vn.hoidanit.jobhunter.util.StringUtils;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    private final EmailService emailService;

    private final FilterBuilder filterBuilder;
    private final FilterSpecificationConverter filterSpecificationConverter;
    private final FilterParser filterParser;

    public ResumeService(ResumeRepository resumeRepository, JobRepository jobRepository, UserRepository userRepository,
            EmailService emailService, FilterBuilder filterBuilder,
            FilterSpecificationConverter filterSpecificationConverter, FilterParser filterParser) {
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.filterBuilder = filterBuilder;
        this.filterSpecificationConverter = filterSpecificationConverter;
        this.filterParser = filterParser;
    }

    public ResultPaginationDTO fetchAllResumes(Specification<Resume> spec, Pageable pageable) {
        Page<Resume> pageResume = this.resumeRepository.findAll(spec, pageable);
        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageResume.getTotalPages());
        meta.setTotal(pageResume.getTotalElements());

        rs.setMeta(meta);

        List<ResResumeDTO> list = pageResume.getContent()
                .stream().map(item -> this.convertToResResumeDTO(item))
                .collect(Collectors.toList());

        rs.setResult(list);

        return rs;
    }

    public Resume fetchResumeById(long id) {
        Optional<Resume> resumeOptional = this.resumeRepository.findById(id);
        if (resumeOptional.isPresent()) {
            return resumeOptional.get();
        }
        return null;
    }

    public Resume handleCreateResume(Resume resume) {
        // check user (thừa)
        if (resume.getUser() != null) {
            Optional<User> userOptional = this.userRepository.findById(resume.getUser().getId());
            if (userOptional.isPresent()) {
                resume.setUser(userOptional.get());
            }
        }

        if (resume.getJob() != null) {
            Optional<Job> jobOptional = this.jobRepository.findById(resume.getJob().getId());
            if (jobOptional.isPresent()) {
                resume.setJob(jobOptional.get());
            }
        }

        return this.resumeRepository.save(resume);
    }

    public Resume handleUpdateResume(Resume resume) {
        // save
        Resume existedResume = this.fetchResumeById(resume.getId());
        if (existedResume != null) {
            existedResume.setStatus(resume.getStatus());
            existedResume = this.resumeRepository.save(existedResume);
        }

        return existedResume;
    }

    public void deleteResume(long id) {
        this.resumeRepository.deleteById(id);
    }

    public ResCreateResumeDTO convertToResCreateResumeDTO(Resume resume) {
        ResCreateResumeDTO res = new ResCreateResumeDTO(
                resume.getId(),
                resume.getEmail(),
                resume.getUrl(),
                resume.getStatus(),
                resume.getCreatedAt(),
                resume.getCreatedBy(),
                new ResCreateResumeDTO.UserResume(
                        resume.getUser().getId(),
                        resume.getUser().getName()),
                new ResCreateResumeDTO.JobResume(
                        resume.getJob().getId(),
                        resume.getJob().getName()));

        return res;
    }

    public ResUpdateResumeDTO convertToResUpdateResumeDTO(Resume resume) {
        ResUpdateResumeDTO res = new ResUpdateResumeDTO(
                resume.getId(),
                resume.getEmail(),
                resume.getUrl(),
                resume.getStatus(),
                resume.getUpdatedAt(),
                resume.getUpdatedBy(),
                new ResUpdateResumeDTO.UserResume(
                        resume.getUser().getId(),
                        resume.getUser().getName()),
                new ResUpdateResumeDTO.JobResume(
                        resume.getJob().getId(),
                        resume.getJob().getName()));
        return res;
    }

    public ResResumeDTO convertToResResumeDTO(Resume resume) {
        ResResumeDTO res = new ResResumeDTO(
                resume.getId(),
                resume.getEmail(),
                resume.getUrl(),
                resume.getStatus(),
                resume.getCreatedAt(),
                resume.getUpdatedAt(),
                resume.getCreatedBy(),
                resume.getUpdatedBy(),
                resume.getJob() != null ? resume.getJob().getCompany().getName() : null,
                new ResResumeDTO.UserResume(
                        resume.getUser().getId(),
                        resume.getUser().getName()),
                new ResResumeDTO.JobResume(
                        resume.getJob().getId(),
                        resume.getJob().getName()));
        return res;
    }

    public boolean checkResumeExistByUserAndJob(Resume resume) {
        if (resume.getUser() == null) {
            return false;
        }
        Optional<User> userOptional = this.userRepository.findById(resume.getUser().getId());
        if (userOptional.isEmpty()) {
            return false;
        }

        if (resume.getJob() == null) {
            return false;
        }
        Optional<Job> jobOptional = this.jobRepository.findById(resume.getJob().getId());
        if (jobOptional.isEmpty()) {
            return false;
        }

        return true;
    }

    public ResultPaginationDTO fetchResumeByUSer(Pageable pageable) {
        // query builder
        String email = SecurityUtil.getCurrentUserLogin().isPresent()
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";

        FilterNode node = filterParser.parse("email='" + email + "'");
        FilterSpecification<Resume> spec = filterSpecificationConverter.convert(node);
        Page<Resume> pageResume = this.resumeRepository.findAll(spec, pageable);

        ResultPaginationDTO rs = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageResume.getTotalPages());
        meta.setTotal(pageResume.getTotalElements());

        rs.setMeta(meta);

        // remove sensitive data
        List<ResResumeDTO> listResume = pageResume.getContent()
                .stream().map(item -> this.convertToResResumeDTO(item))
                .collect(Collectors.toList());

        rs.setResult(listResume);

        return rs;
    }

    public ResultPaginationDTO fetchResumeByCompany(
            Specification<Resume> spec,
            Pageable pageable) {
        List<Long> arrJobIds = null;
        String email = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        User currentUser = this.userRepository.findByEmail(email);
        if (currentUser != null) {
            Company userCompany = currentUser.getCompany();
            if (userCompany != null) {
                List<Job> companyJobs = userCompany.getJobs();
                if (companyJobs != null && companyJobs.size() > 0) {
                    arrJobIds = companyJobs.stream().map(x -> x.getId())
                            .collect(Collectors.toList());
                }
            }
        }

        Specification<Resume> jobInSpec = filterSpecificationConverter.convert(filterBuilder.field("job")
                .in(filterBuilder.input(arrJobIds)).get());

        Specification<Resume> finalSpec = jobInSpec.and(spec);
        ResultPaginationDTO resumes = this.fetchAllResumes(finalSpec, pageable);

        return resumes;
    }

    public void sendResumeEmail(Long id, ResEmailJob.TimeEmail timeEmail) {
        Resume resume = fetchResumeById(id);
        if (resume != null) {
            Job job = resume.getJob();
            if (job != null) {
                ResEmailJob jobEmail = this.convertJobToSendEmail(resume.getJob());
                jobEmail.setTimeEmail(timeEmail);
                this.emailService.sendEmailFromTemplateSync(
                        resume.getEmail(),
                        "Cơ hội việc làm hot đang chờ đón bạn, khám phá ngay",
                        "resume",
                        resume.getUser().getName(),
                        jobEmail);
            }
        }
    }

    public ResEmailJob convertJobToSendEmail(Job job) {
        ResEmailJob res = new ResEmailJob();
        String slugNameJob = StringUtils.convertSlug(job.getName());
        res.setId(job.getId());
        res.setName(job.getName());
        res.setSlugName(slugNameJob);
        res.setSalary(job.getSalary());
        res.setLocation(job.getLocation());
        res.setCompany(
                new ResEmailJob.CompanyEmail(job.getCompany().getName()));
        List<Skill> skills = job.getSkills();
        List<ResEmailJob.SkillEmail> s = skills.stream().map(skill -> new ResEmailJob.SkillEmail(skill.getName()))
                .collect(Collectors.toList());
        res.setSkills(s);

        return res;
    }
}
