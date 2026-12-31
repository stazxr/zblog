package com.github.stazxr.zblog.notification.domain.dto;

import javax.validation.constraints.*;

public class NoticeDto {
    @NotBlank
    @Size(max = 100)
    private String title;

    @NotBlank
    @Size(max = 500)
    private String content;

    @Size(max = 500)
    private String link;

    private boolean requireAck;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public boolean isRequireAck() { return requireAck; }
    public void setRequireAck(boolean requireAck) { this.requireAck = requireAck; }

    public static class Read {
        @NotNull
        @Min(1)
        private Long id;

        private boolean through;
        private boolean confirm;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public boolean isThrough() { return through; }
        public void setThrough(boolean through) { this.through = through; }
        public boolean isConfirm() { return confirm; }
        public void setConfirm(boolean confirm) { this.confirm = confirm; }
    }
}
