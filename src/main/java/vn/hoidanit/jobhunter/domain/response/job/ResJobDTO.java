package vn.hoidanit.jobhunter.domain.response.job;

import java.time.Instant;

import lombok.Getter;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.JobLevelEnum;

@Getter
@Setter
public class ResJobDTO {
    private long id;
    private String name;
    private String location;
    private double salary;
    private int quantity;
    private JobLevelEnum level;
    private String description;
    private Instant startDate;
    private Instant endDate;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    private SkillCompany skill;

    @Getter
    @Setter
    public class SkillCompany {
        private long id;
        private String name;
    }
}
