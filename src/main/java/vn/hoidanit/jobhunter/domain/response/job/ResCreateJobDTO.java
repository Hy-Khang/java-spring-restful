package vn.hoidanit.jobhunter.domain.response.job;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.JobLevelEnum;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResCreateJobDTO {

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
    private List<SkillCompany> skills;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class SkillCompany {
        private String name;
    }

}
