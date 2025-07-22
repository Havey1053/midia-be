package dev.huyhoangg.midia.business.user;

public interface UserInteractionService {

    boolean toggleFollow(String currentUserId, String targetUserId);

    boolean toggleBlock(String currentUserId, String targetUserId);
}
