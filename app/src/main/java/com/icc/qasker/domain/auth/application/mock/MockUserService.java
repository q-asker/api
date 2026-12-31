package com.icc.qasker.domain.auth.application.mock;

import com.icc.qasker.domain.auth.application.UserService;
import com.icc.qasker.domain.auth.model.User;
import com.icc.qasker.domain.auth.repository.UserRepository;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 부하 트레이스용 user mock(@Profile("mock")). 읽기는 실 서비스에 위임하고, 닉네임 변경(기존 행 UPDATE)은 변경→원복으로 순증 0을 유지한다(별개
 * 트랜잭션 2건이라 UPDATE 두 번이 실 URI로 태깅되고 데이터는 불변).
 */
@Service
@Primary
@Profile("mock")
public class MockUserService extends UserService {

  private final UserService real;

  public MockUserService(
      UserRepository userRepository, @Qualifier("userService") UserService real) {
    super(userRepository);
    this.real = real;
  }

  @Override
  public User getUser(String userId) {
    return real.getUser(userId);
  }

  @Override
  public void checkUserExists(String userId) {
    real.checkUserExists(userId);
  }

  @Override
  // 상위 클래스 메서드의 @Transactional 이 상속되지 않도록 비트랜잭션을 명시한다 — 변경·원복이 별개 트랜잭션 2건이어야 한다.
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public void changeNickName(String userId, String nickname) {
    String original = real.getUser(userId).getNickname();
    real.changeNickName(userId, nickname);
    real.changeNickName(userId, original);
  }

  @Override
  public Map<String, User> findUsers(List<String> userIds) {
    return real.findUsers(userIds);
  }
}
