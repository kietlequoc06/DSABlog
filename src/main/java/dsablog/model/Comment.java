package dsablog.model;

import java.sql.Timestamp;

/** Bình luận dưới một bài viết. "Xóa" bình luận thực chất là đặt hidden = true. */
public class Comment {

    private int id;
    private int postId;
    private int userId;
    private String content;
    private boolean hidden;
    private Timestamp createdAt;

    // Dữ liệu JOIN để hiển thị
    private String userName;
    private String postTitle; // tiêu đề bài viết, dùng khi hiển thị ở trang quản lý bình luận

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }
}
