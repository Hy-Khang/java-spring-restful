package vn.hoidanit.jobhunter.domain.request;

import lombok.Getter;
import lombok.Setter;
import vn.hoidanit.jobhunter.domain.response.email.ResEmailJob;

@Getter
@Setter
public class ReqSendEmailResume {
    private Long id;
    private ResEmailJob.TimeEmail timeEmail;
}
