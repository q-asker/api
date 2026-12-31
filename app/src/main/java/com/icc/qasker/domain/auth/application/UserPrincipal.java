package com.icc.qasker.domain.auth.application;

import com.icc.qasker.domain.auth.model.User;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Data
@AllArgsConstructor
public class UserPrincipal implements OAuth2User {

  private User user;
  private Map<String, Object> attributes;

  @Override
  public String getName() {
    return user.getUserId();
  }

  @Override
  public Map<String, Object> getAttributes() {
    return attributes;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    Collection<GrantedAuthority> collect = new ArrayList<GrantedAuthority>();
    collect.add(() -> user.getRole());
    return collect;
  }
}
