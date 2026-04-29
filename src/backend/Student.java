package backend;

public class Student {
    private String id, name, grade, parentId;
    private int age;
    public Student(String id, String name, String grade, int age, String parentId) {
        this.id = id; this.name = name; this.grade = grade; this.age = age; this.parentId = parentId;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getGrade() { return grade; }
    public int getAge() { return age; }
    public String getParentId() { return parentId; }
}
