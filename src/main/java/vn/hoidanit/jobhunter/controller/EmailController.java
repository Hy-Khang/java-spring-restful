package vn.hoidanit.jobhunter.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.hoidanit.jobhunter.service.EmailService;
import vn.hoidanit.jobhunter.service.SubscriberService;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1")
public class EmailController {
    private final EmailService emailService;
    private final SubscriberService subscriberService;

    public EmailController(EmailService emailService, SubscriberService subscriberService) {
        this.emailService = emailService;
        this.subscriberService = subscriberService;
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

    @GetMapping("/email")
    @ApiMessage("Send simple email")
    public String sendSubscriberEmail() {
        this.subscriberService.sendSubscribersEmailJobs();
        return "ok";
    }
}
