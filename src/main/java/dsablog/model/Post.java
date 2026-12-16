package dsablog.model;

import java.sql.Timestamp;

/**
 * Bài viết. Dùng java.sql.Timestamp (là java.util.Date) cho createdAt để
 * thẻ &lt;fmt:formatDate&gt; của JSTL định dạng được.
 *
 * <p>authorName và categoryName không phải cột của bảng Post: chúng được JOIN
 * từ bảng Users/Category để JSP hiển thị trực tiếp.
 * Khi lấy DANH SÁCH bài, không đọc cột content (có thể rất dài).
 */
public class Post {

    private int id;
    private int authorId;
    private int categoryId;
    private String title;
    private String content;      // Markdown
    private String difficulty;   // EASY | MEDIUM | HARD | null (bài lý thuyết)
    private String timeComplexity;
    private String spaceComplexity;
    private String problemUrl;
    private boolean hidden;
    private int viewCount;
    private Timestamp createdAt;

    // Dữ liệu JOIN để hiển thị
    private String authorName;
    private String categoryName;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public void setTimeComplexity(String timeComplexity) {
        this.timeComplexity = timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public void setSpaceComplexity(String spaceComplexity) {
        this.spaceComplexity = spaceComplexity;
    }

    public String getProblemUrl() {
        return problemUrl;
    }

    public void setProblemUrl(String problemUrl) {
        this.problemUrl = problemUrl;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
