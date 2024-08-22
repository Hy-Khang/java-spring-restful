package vn.hoidanit.jobhunter.domain.response.resume;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.JobLevelEnum;
import vn.hoidanit.jobhunter.util.constant.ResumeStatusEnum;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResUpdateResumeDTO {

    private long id;
    private String email;
    private String url;
    private ResumeStatusEnum status;
    private Instant updatedAt;
    private String updatedBy;

    private UserResume user;
    private JobResume job;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class UserResume {
        private long id;
        private String name;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class JobResume {
        private long id;
        private String name;
    }

}
