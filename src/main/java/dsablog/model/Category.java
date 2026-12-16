package dsablog.model;

/** Danh mục chủ đề, ví dụ: Array, Linked List, Tree... */
public class Category {

    private int id;
    private String name;
    private String description;
    private int postCount; // Số lượng bài viết thuộc danh mục (dùng cho quản trị/thống kê)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPostCount() {
        return postCount;
    }

    public void setPostCount(int postCount) {
        this.postCount = postCount;
    }
}
