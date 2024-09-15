package vn.hoidanit.jobhunter.domain.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.hoidanit.jobhunter.util.constant.GenderEnum;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ResUserDTO {
    private long id;
    private String email;
    private String name;
    private int age;
    private GenderEnum gender; // MALE/FEMALE
    private String address;
    private Instant createdAt;
    private Instant updatedAt;
    private CompanyUser company;
    private RoleUser role;

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class CompanyUser {
        private long id;
        private String name;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class RoleUser {
        private long id;
        private String name;
    }

}
