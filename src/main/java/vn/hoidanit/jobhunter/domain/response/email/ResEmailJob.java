package vn.hoidanit.jobhunter.domain.response.email;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class ResEmailJob {
    private long id;
    private String name;
    private String slugName;
    private double salary;
    private String location;
    private CompanyEmail company;
    private List<SkillEmail> skills;
    private TimeEmail timeEmail;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class CompanyEmail {
        private String name;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class SkillEmail {
        private String name;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class TimeEmail {
        private LocalTime hour;
        private Instant dateStart;
        private Instant dateEnd;
    }
}
