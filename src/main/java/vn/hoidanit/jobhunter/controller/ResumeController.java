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
import vn.hoidanit.jobhunter.domain.Resume;
import vn.hoidanit.jobhunter.domain.request.ReqSendEmailResume;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.resume.ResCreateResumeDTO;
import vn.hoidanit.jobhunter.domain.response.resume.ResResumeDTO;
import vn.hoidanit.jobhunter.domain.response.resume.ResUpdateResumeDTO;
import vn.hoidanit.jobhunter.service.ResumeService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/resumes")
    @ApiMessage("Create a resume")
    public ResponseEntity<ResCreateResumeDTO> createResume(@Valid @RequestBody Resume resume)
            throws IdInvalidException {
        boolean isExist = this.resumeService.checkResumeExistByUserAndJob(resume);

        if (!isExist) {
            throw new IdInvalidException("User or job not exist.");
        }

        Resume newResume = this.resumeService.handleCreateResume(resume);

        ResCreateResumeDTO res = this.resumeService.convertToResCreateResumeDTO(newResume);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/resumes")
    @ApiMessage("Update a resume")
    public ResponseEntity<ResUpdateResumeDTO> updateResume(@RequestBody Resume resume)
            throws IdInvalidException {
        Resume existedResume = this.resumeService.fetchResumeById(resume.getId());
        if (existedResume == null) {
            throw new IdInvalidException("Resume không tồn tại");
        }

        existedResume = this.resumeService.handleUpdateResume(resume);

        ResUpdateResumeDTO res = this.resumeService.convertToResUpdateResumeDTO(existedResume);

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/resumes/{id}")
    @ApiMessage("Delete a resume")
    public ResponseEntity<Void> deleteResume(@PathVariable("id") long id) throws IdInvalidException {
        Resume existedResume = this.resumeService.fetchResumeById(id);
        if (existedResume == null) {
            throw new IdInvalidException("Resume không tồn tại");
        }
        this.resumeService.deleteResume(id);
        return ResponseEntity.ok(null);
    }

    @GetMapping("/resumes/{id}")
    @ApiMessage("Fetch a resume")
    public ResponseEntity<ResResumeDTO> getResumeById(@PathVariable("id") long id) throws IdInvalidException {
        Resume existedResume = this.resumeService.fetchResumeById(id);
        if (existedResume == null) {
            throw new IdInvalidException("Resume không tồn tại");
        }

        ResResumeDTO res = this.resumeService.convertToResResumeDTO(existedResume);

        return ResponseEntity.ok(res);
    }

    @GetMapping("/resumes")
    @ApiMessage("Fetch all resume with paginate")
    public ResponseEntity<ResultPaginationDTO> fetchAllResumes(
            @Filter Specification<Resume> spec,
            Pageable pageable) {
        ResultPaginationDTO resumes = this.resumeService.fetchAllResumes(spec, pageable);

        return ResponseEntity.ok().body(resumes);
    }

    @GetMapping("/resumes/by-user-company")
    @ApiMessage("Fetch all resume with paginate")
    public ResponseEntity<ResultPaginationDTO> fetchAllResumesByCompany(
            @Filter Specification<Resume> spec,
            Pageable pageable) {
        ResultPaginationDTO resumes = this.resumeService.fetchResumeByCompany(spec, pageable);

        return ResponseEntity.ok().body(resumes);
    }

    @PostMapping("/resumes/by-user")
    @ApiMessage("Fetch list resumes by user")
    public ResponseEntity<ResultPaginationDTO> fetchResumeByUSer(Pageable pageable) {

        ResultPaginationDTO resumes = this.resumeService.fetchResumeByUSer(pageable);

        return ResponseEntity.ok(resumes);
    }

    @PostMapping("/resumes/send-email")
    @ApiMessage("Send resume email")
    public String sendResumeEmail(
            @RequestBody ReqSendEmailResume request) {
        this.resumeService.sendResumeEmail(request.getId(), request.getTimeEmail());
        return "ok";
    }
}
