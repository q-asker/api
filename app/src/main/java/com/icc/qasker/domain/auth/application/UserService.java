package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public User getUser(String userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new CustomException(ExceptionMessage.USER_NOT_FOUND));
  }

  public void checkUserExists(String userId) {
    if (!userRepository.existsById(userId)) {
      throw new CustomException(ExceptionMessage.USER_NOT_FOUND);
    }
  }

  @Transactional
  public void changeNickName(String userId, String nickname) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.USER_NOT_FOUND));
    user.changeNickname(nickname);
  }

  /** User IN 쿼리 1번으로 일괄 조회해 id 로 찾게 한다. */
  public Map<String, User> findUsers(List<String> userIds) {
    return userRepository.findAllById(userIds).stream()
        .collect(Collectors.toMap(User::getUserId, Function.identity()));
  }
}
