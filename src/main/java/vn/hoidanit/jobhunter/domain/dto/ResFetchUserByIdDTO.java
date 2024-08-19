package vn.hoidanit.jobhunter.domain.dto;

import java.time.Instant;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.GenderEnum;

@Getter
@Setter
public class ResFetchUserByIdDTO {
    private long id;
    private String email;
    private String name;
    private int age;

    @Enumerated(EnumType.STRING)
    private GenderEnum gender; // MALE/FEMALE

    private String address;
    private Instant createdAt;
    private Instant updatedAt;
}
