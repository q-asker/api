package com.icc.qasker.domain.auth.repository;

import com.icc.qasker.domain.auth.dto.response.UserInfoResponse;
import com.icc.qasker.domain.auth.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

  @Query(
      "SELECT new com.icc.qasker.domain.auth.dto.response.UserInfoResponse(u.userId, u.nickname) "
          + "FROM User u WHERE u.userId IN :userIds")
  List<UserInfoResponse> findNicknamesByUserIds(@Param("userIds") List<String> userIds);
}
