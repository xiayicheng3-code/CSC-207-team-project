package use_case.comments;

import entity.Comment;
import java.util.List;

public interface CommentDataAccessInterface {
    List<Comment> findByPaper(String paperId);
    Comment findById(String id);
    void add(Comment comment);
    void update(Comment comment);
    void delete(String id);
}
