package vn.hoidanit.jobhunter.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turkraft.springfilter.boot.Filter;

import jakarta.validation.Valid;
import vn.hoidanit.jobhunter.domain.Job;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResCreateJobDTO;
import vn.hoidanit.jobhunter.domain.response.job.ResUpdateJobDTO;
import vn.hoidanit.jobhunter.service.JobService;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/jobs")
    public ResponseEntity<ResultPaginationDTO> fetchAllJobs(
            @Filter Specification<Job> spec,
            Pageable pageable) {
        ResultPaginationDTO jobs = this.jobService.fetchAllJobs(spec, pageable);

        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<Job> fetchJob(@PathVariable("id") long id) throws IdInvalidException {
        Job existedJob = this.jobService.fetchJobById(id);
        if (existedJob == null) {
            throw new IdInvalidException("Job không tồn tại");
        }
        return ResponseEntity.ok(existedJob);
    }

    @PostMapping("/jobs")
    public ResponseEntity<ResCreateJobDTO> createJob(@Valid @RequestBody Job job) throws IdInvalidException {
        Job newJob = this.jobService.handleCreateJob(job);

        ResCreateJobDTO res = this.jobService.convertToResCreateJobDTO(newJob);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/jobs")
    public ResponseEntity<ResUpdateJobDTO> updateJob(@Valid @RequestBody Job job) throws IdInvalidException {
        Job existedJob = this.jobService.fetchJobById(job.getId());
        if (existedJob == null) {
            throw new IdInvalidException("Job không tồn tại");
        }

        existedJob = this.jobService.handleUpdateJob(job, existedJob);

        ResUpdateJobDTO res = this.jobService.convertToResUpdateJobDTO(existedJob);

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable("id") long id) throws IdInvalidException {
        Job existedJob = this.jobService.fetchJobById(id);
        if (existedJob == null) {
            throw new IdInvalidException("Job không tồn tại");
        }
        this.jobService.deleteJob(id);
        return ResponseEntity.ok(null);
    }

    @GetMapping("/jobs/by-user-company")
    public ResponseEntity<ResultPaginationDTO> fetchAllJobsByUserCompany(
            @Filter Specification<Job> spec,
            Pageable pageable) {

        ResultPaginationDTO jobs = this.jobService.fetchJobsByUserCompany(spec, pageable);

        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/jobs/by-company/{id}")
    public ResponseEntity<ResultPaginationDTO> fetchJobsByCompanyId(
            @Filter Specification<Job> spec,
            Pageable pageable,
            @PathVariable("id") long id) throws IdInvalidException {
        ResultPaginationDTO listJob = this.jobService.fetchJobsByCompanyId(id, spec, pageable);

        if (listJob == null) {
            throw new IdInvalidException("Job không tồn tại");
        }

        return ResponseEntity.ok(listJob);
    }

}
