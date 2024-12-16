package vn.hoidanit.jobhunter.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.turkraft.springfilter.boot.Filter;

import jakarta.validation.Valid;
import vn.hoidanit.jobhunter.domain.Subscriber;
import vn.hoidanit.jobhunter.domain.response.ResultPaginationDTO;
import vn.hoidanit.jobhunter.service.SubscriberService;
import vn.hoidanit.jobhunter.util.SecurityUtil;
import vn.hoidanit.jobhunter.util.annotation.ApiMessage;
import vn.hoidanit.jobhunter.util.error.IdInvalidException;

@RestController
@RequestMapping("/api/v1")
public class SubscriberController {
    private final SubscriberService subscriberService;

    public SubscriberController(SubscriberService subscriberService) {
        this.subscriberService = subscriberService;
    }

    @GetMapping("/subscribers")
    public ResponseEntity<ResultPaginationDTO> getSubscribersByUser(
            @Filter Specification<Subscriber> spec,
            Pageable pageable) {
        ResultPaginationDTO subscribers = this.subscriberService.fetchAllSubscribers(spec, pageable);

        return ResponseEntity.ok(subscribers);
    }

    @PostMapping("/subscribers")
    @ApiMessage("Create a subscriber")
    public ResponseEntity<Subscriber> createSubscriber(@Valid @RequestBody Subscriber subscriber)
            throws IdInvalidException {
        boolean checkEmailExist = subscriberService.isEmailExisted(subscriber.getEmail());
        if (checkEmailExist) {
            throw new IdInvalidException("Gmail đã tồn tại");
        }

        Subscriber newSubscriber = this.subscriberService.handleCreateSubscriber(subscriber);

        return ResponseEntity.status(HttpStatus.CREATED).body(newSubscriber);
    }

    @PutMapping("/subscribers")
    @ApiMessage("Update a subscriber")
    public ResponseEntity<Subscriber> updateSubscriber(@RequestBody Subscriber subscriber)
            throws IdInvalidException {
        Subscriber subsDB = this.subscriberService.fetchSubscriberById(subscriber.getId());
        if (subsDB == null) {
            throw new IdInvalidException("Subscriber không tồn tại");
        }

        subsDB = this.subscriberService.handleUpdateSubscriber(subsDB, subscriber);

        return ResponseEntity.ok(subsDB);
    }

    @PostMapping("/subscribers/skills")
    @ApiMessage("Get subscribers's skill")
    public ResponseEntity<Subscriber> fetchSubscriberSkill() throws IdInvalidException {
        String email = SecurityUtil.getCurrentUserLogin().isPresent() == true
                ? SecurityUtil.getCurrentUserLogin().get()
                : "";
        return ResponseEntity.ok(this.subscriberService.findByEmail(email));
    }

}
