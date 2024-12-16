package vn.hoidanit.jobhunter.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.hoidanit.jobhunter.domain.Skill;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.domain.response.skill.ResCreateSkillDTO;
import vn.hoidanit.jobhunter.domain.response.skill.ResSkillDTO;
import vn.hoidanit.jobhunter.domain.response.skill.ResUpdateSkillDTO;
import vn.hoidanit.jobhunter.repository.SkillRepository;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public ResultPaginationDTO fetchAllSkills(Specification<Skill> spec, Pageable pageable) {
        Page<Skill> pageSkill = this.skillRepository.findAll(spec, pageable);
        ResultPaginationDTO resultPaginationDTO = new ResultPaginationDTO();
        ResultPaginationDTO.Meta meta = new ResultPaginationDTO.Meta();

        meta.setPage(pageable.getPageNumber() + 1);
        meta.setPageSize(pageable.getPageSize());
        meta.setPages(pageSkill.getTotalPages());
        meta.setTotal(pageSkill.getTotalElements());

        resultPaginationDTO.setMeta(meta);
        resultPaginationDTO.setResult(pageSkill.getContent());

        return resultPaginationDTO;
    }

    public Skill fetchSkillById(long id) {
        Optional<Skill> skillOptional = this.skillRepository.findById(id);
        if (skillOptional.isPresent()) {
            return skillOptional.get();
        }
        return null;
    }

    public Skill handleCreateSkill(Skill skill) {
        return this.skillRepository.save(skill);
    }

    public Skill handleUpdateSkill(Skill skill) {
        Skill existedSkill = this.fetchSkillById(skill.getId());
        if (existedSkill != null) {
            existedSkill.setName(skill.getName());
            existedSkill = this.skillRepository.save(existedSkill);
        }
        return existedSkill;
    }

    public boolean isSkillNameExisted(String name) {
        return this.skillRepository.existsByName(name);
    }

    public ResCreateSkillDTO convertToResCreateSkillDTO(Skill skill) {
        ResCreateSkillDTO res = new ResCreateSkillDTO();
        res.setId(skill.getId());
        res.setName(skill.getName());
        res.setCreatedAt(skill.getCreatedAt());
        return res;
    }

    public ResUpdateSkillDTO convertToResUpdateSkillDTO(Skill skill) {
        ResUpdateSkillDTO res = new ResUpdateSkillDTO();
        res.setId(skill.getId());
        res.setName(skill.getName());
        res.setUpdatedAt(skill.getUpdatedAt());
        return res;
    }

    public ResSkillDTO convertToResSkillDTO(Skill skill) {
        ResSkillDTO res = new ResSkillDTO();
        res.setId(skill.getId());
        res.setName(skill.getName());
        res.setCreatedAt(skill.getCreatedAt());
        res.setUpdatedAt(skill.getUpdatedAt());
        return res;
    }

    // public List<Skill> fetchSkillsById(List<Long> ids) {
    // List<Skill> skills = this.skillRepository.findAllById(ids);
    // return skills;
    // }

    public void handleDeleteSkill(long id) {
        Skill existedSkill = this.fetchSkillById(id);
        existedSkill.getJobs().forEach(job -> job.getSkills().remove(existedSkill));
        existedSkill.getSubscribers().forEach(subscriber -> subscriber.getSkills().remove(existedSkill));

        this.skillRepository.delete(existedSkill);
    }
}
