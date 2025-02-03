package vn.hoidanit.jobhunter.controller;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.hoidanit.jobhunter.domain.response.email.ResEmailJob.TimeEmail;
import vn.hoidanit.jobhunter.service.EmailService;
import vn.hoidanit.jobhunter.service.ResumeService;
import vn.hoidanit.jobhunter.service.SubscriberService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1")
public class EmailController {
    private final EmailService emailService;
    private final SubscriberService subscriberService;
    private final ResumeService resumeService;

    public EmailController(EmailService emailService, SubscriberService subscriberService,
            ResumeService resumeService) {
        this.emailService = emailService;
        this.subscriberService = subscriberService;
        this.resumeService = resumeService;
    }

    // @GetMapping("/email")
    // @ApiMessage("Send simple email")
    // public String sendSimpleEmail() {
    // this.emailService.sendEmailSync("khangnhps35082@fpt.edu.vn",
    // "test send email", "<h1> <b> Hello </b> </h1>",
    // false,
    // true);
    // ;
    // this.emailService.sendEmailFromTemplateSync("khangnhps35082@fpt.edu.vn",
    // "test send email", "job");
    // return "ok";
    // }

    @Scheduled(cron = "0 0/1 * * * ?")
    @GetMapping("/email")
    @ApiMessage("Send subscriber email")
    public String sendSubscriberEmail() {
        this.subscriberService.sendSubscribersEmailJobs();
        return "ok";
    }

}
