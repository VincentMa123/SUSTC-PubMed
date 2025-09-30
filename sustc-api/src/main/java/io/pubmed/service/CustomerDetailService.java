package io.pubmed.service;

import io.pubmed.model.CostumerDetail;
import org.springframework.security.core.Authentication;

public interface CustomerDetailService {
    public boolean authenticate(Authentication authentication);
    public String getRole(Authentication authentication);
    public boolean register(CostumerDetail costumerDetail);
    public boolean usernameAlreadyExist(CostumerDetail costumerDetail);
}
