package com.smartta.models;

public class Summary {
    private String id;
    private String content;
    private String instructorId;
    private String instructorName;
    private long createdAt;
    private String lectureContent;

    public Summary() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getInstructorId() { return instructorId; }
    public void setInstructorId(String instructorId) { this.instructorId = instructorId; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getLectureContent() { return lectureContent; }
    public void setLectureContent(String lectureContent) { this.lectureContent = lectureContent; }
}