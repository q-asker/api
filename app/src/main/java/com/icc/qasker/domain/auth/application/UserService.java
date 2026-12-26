package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.dto.response.UserInfoResponse;
import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import com.icc.qasker.domain.common.error.CustomException;
import com.icc.qasker.domain.common.error.ExceptionMessage;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public String getUserNickname(String userId) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new CustomException(ExceptionMessage.USER_NOT_FOUND));
    return user.getNickname();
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

  public Map<String, String> getNickNames(List<String> userIds) {
    List<UserInfoResponse> userInfoResponses = userRepository.findNicknamesByUserIds(userIds);
    return userInfoResponses.stream()
        .collect(Collectors.toMap(UserInfoResponse::userId, UserInfoResponse::nickname));
  }
}
