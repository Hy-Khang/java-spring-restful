package vn.hoidanit.jobhunter.domain.response.skill;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResSkillDTO {
    private long id;
    private String name;
    private Instant createdAt;
    private Instant updatedAt;
}
