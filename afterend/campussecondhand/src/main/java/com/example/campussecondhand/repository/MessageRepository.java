package com.example.campussecondhand.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.campussecondhand.dto.ConversationSummary;
import com.example.campussecondhand.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface MessageRepository extends BaseMapper<Message> {

    @Select("SELECT * FROM messages WHERE deleted = 0 AND receiver_id = #{userId} ORDER BY created_time DESC")
    List<Message> findByReceiverId(@Param("userId") Long userId);

    @Select("SELECT * FROM messages WHERE deleted = 0 AND sender_id = #{userId} ORDER BY created_time DESC")
    List<Message> findBySenderId(@Param("userId") Long userId);

    @Select("SELECT * FROM messages WHERE deleted = 0 AND ((sender_id = #{user1Id} AND receiver_id = #{user2Id}) OR (sender_id = #{user2Id} AND receiver_id = #{user1Id})) ORDER BY created_time ASC")
    List<Message> findConversation(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);

    @Select("SELECT COUNT(*) FROM messages WHERE deleted = 0 AND receiver_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Long userId);

    @Select("""
            SELECT p.peer_id, u.username, u.avatar, p.latest_id,
                   CASE WHEN m.content LIKE 'data:image/%' THEN '[图片]' ELSE LEFT(m.content, 80) END,
                   m.created_time, p.unread_count
            FROM (
                SELECT peer_id, MAX(id) AS latest_id, SUM(unread) AS unread_count
                FROM (
                    SELECT id, CASE WHEN sender_id = #{userId} THEN receiver_id ELSE sender_id END AS peer_id,
                           CASE WHEN receiver_id = #{userId} AND is_read = 0 THEN 1 ELSE 0 END AS unread
                    FROM messages WHERE deleted = 0 AND (sender_id = #{userId} OR receiver_id = #{userId})
                ) scoped
                GROUP BY peer_id
            ) p JOIN messages m ON m.id = p.latest_id
            LEFT JOIN users u ON u.id = p.peer_id AND u.deleted = 0
            WHERE (#{beforeId} IS NULL OR p.latest_id < #{beforeId})
            ORDER BY p.latest_id DESC LIMIT #{limit}
            """)
    List<ConversationSummary> findInbox(@Param("userId") Long userId, @Param("beforeId") Long beforeId,
                                        @Param("limit") int limit);

    @Select("""
            SELECT * FROM messages
            WHERE deleted = 0 AND ((sender_id = #{userId} AND receiver_id = #{peerId})
                OR (sender_id = #{peerId} AND receiver_id = #{userId}))
                AND (#{beforeId} IS NULL OR id < #{beforeId})
            ORDER BY id DESC LIMIT #{limit}
            """)
    List<Message> findConversationPage(@Param("userId") Long userId, @Param("peerId") Long peerId,
                                       @Param("beforeId") Long beforeId, @Param("limit") int limit);

    @Select("""
            SELECT product_id FROM messages
            WHERE deleted = 0 AND product_id IS NOT NULL AND ((sender_id = #{userId} AND receiver_id = #{peerId})
                OR (sender_id = #{peerId} AND receiver_id = #{userId}))
            ORDER BY id DESC LIMIT 1
            """)
    Long findLatestProduct(@Param("userId") Long userId, @Param("peerId") Long peerId);

    @Update("UPDATE messages SET is_read = 1 WHERE deleted = 0 AND receiver_id = #{userId} AND sender_id = #{peerId} AND is_read = 0")
    int markConversationRead(@Param("userId") Long userId, @Param("peerId") Long peerId);
}
