package vn.hoidanit.jobhunter.domain.response.resume;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.ResumeStatusEnum;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResCreateResumeDTO {

    private long id;
    private String email;
    private String url;
    private ResumeStatusEnum status;
    private Instant createdAt;
    private String createdBy;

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
