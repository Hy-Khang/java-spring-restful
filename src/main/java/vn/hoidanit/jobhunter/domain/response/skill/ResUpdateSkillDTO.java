package vn.hoidanit.jobhunter.domain.response.skill;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResUpdateSkillDTO {
    private long id;
    private String name;
    private Instant updatedAt;
}
