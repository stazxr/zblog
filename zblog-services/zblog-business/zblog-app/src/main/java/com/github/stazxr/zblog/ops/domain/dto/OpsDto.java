package com.github.stazxr.zblog.ops.domain.dto;

import lombok.Data;
import javax.validation.constraints.*;

public class OpsDto {
    @Data
    public static class Notice {
        @NotBlank @Size(max = 100)
        private String title;
        @NotBlank @Size(max = 500)
        private String content;
    }

    @Data
    public static class Read {
        @NotNull @Min(1)
        private Long id;
        private boolean through;
    }

    @Data
    public static class Rule {
        @NotNull
        private Boolean enabled;
        @NotNull @Min(5) @Max(3600)
        private Integer seconds;
        @NotNull @Min(1) @Max(10000)
        private Integer requests;
        @NotNull @Min(0)
        private Integer revision;
    }

    @Data
    public static class Ip {
        @NotBlank @Size(max = 45)
        private String ip;
    }

    @lombok.Getter @lombok.Setter
    public static class Block extends Ip {
        @NotBlank @Size(max = 160)
        private String reason;
        @NotNull @Min(0) @Max(525600)
        private Integer minutes;
    }

    @Data
    public static class Verify {
        @NotNull @Pattern(regexp = "[a-f0-9]{32}")
        private String id;
    }
}
