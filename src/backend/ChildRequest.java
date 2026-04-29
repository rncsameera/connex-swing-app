package backend;

import java.sql.Timestamp;

public class ChildRequest {
    private String requestId, parentId, name, grade, status;
    private int age;
    private Timestamp requestedAt;

    public ChildRequest(String requestId, String parentId, String name, String grade, int age, String status, Timestamp requestedAt) {
        this.requestId = requestId;
        this.parentId = parentId;
        this.name = name;
        this.grade = grade;
        this.age = age;
        this.status = status;
        this.requestedAt = requestedAt;
    }
    public String getRequestId() { return requestId; }
    public String getParentId() { return parentId; }
    public String getName() { return name; }
    public String getGrade() { return grade; }
    public int getAge() { return age; }
    public String getStatus() { return status; }
    public Timestamp getRequestedAt() { return requestedAt; }
}
