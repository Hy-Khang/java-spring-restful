package vn.hoidanit.jobhunter.controller;

import java.util.List;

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
import vn.hoidanit.jobhunter.domain.Skill;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.skill.ResCreateSkillDTO;
import vn.hoidanit.jobhunter.domain.response.skill.ResUpdateSkillDTO;
import vn.hoidanit.jobhunter.service.SkillService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping("/skills")
    public ResponseEntity<ResultPaginationDTO> getAllSkill(
            @Filter Specification<Skill> spec,
            Pageable pageable) {

        ResultPaginationDTO skills = this.skillService.fetchAllSkills(spec, pageable);

        return ResponseEntity.ok(skills);
    }

    @PostMapping("/skills")
    public ResponseEntity<ResCreateSkillDTO> createSkill(@Valid @RequestBody Skill skill) throws IdInvalidException {
        boolean isSkillNameExisted = this.skillService.isSkillNameExisted(skill.getName());

        if (isSkillNameExisted) {
            throw new IdInvalidException("Skill " + skill.getName() + " đã tồn tại");
        }

        Skill newSkill = this.skillService.handleCreateSkill(skill);
        ResCreateSkillDTO res = this.skillService.convertToResCreateSkillDTO(newSkill);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/skills")
    public ResponseEntity<ResUpdateSkillDTO> updateSkill(@Valid @RequestBody Skill skill) throws IdInvalidException {
        boolean isSkillNameExisted = this.skillService.isSkillNameExisted(skill.getName());
        if (isSkillNameExisted) {
            throw new IdInvalidException("Skill name " + skill.getName() + " đã tồn tại");
        }

        Skill existedSkill = this.skillService.handleUpdateSkill(skill);
        if (existedSkill == null) {
            throw new IdInvalidException("Skill với id " + skill.getId() + " không tồn tại");
        }

        ResUpdateSkillDTO res = this.skillService.convertToResUpdateSkillDTO(existedSkill);

        return ResponseEntity.ok(res);
    }

    @DeleteMapping("/skills/{id}")
    @ApiMessage("Delete a skill")
    public ResponseEntity<Void> deleteSkill(@PathVariable("id") long id) throws IdInvalidException {
        Skill existingSkill = this.skillService.fetchSkillById(id);

        if (existingSkill == null) {
            throw new IdInvalidException("Skill có Id " + id + " không tồn tại.");
        }

        this.skillService.handleDeleteSkill(id);
        return ResponseEntity.ok(null);
    }
}
