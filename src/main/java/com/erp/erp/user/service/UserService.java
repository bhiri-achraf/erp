package com.erp.erp.user.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.user.dto.CreateUserDto;
import com.erp.erp.user.dto.UpdateRolesDto;
import com.erp.erp.user.dto.UserResponse;
import com.erp.erp.user.entity.User;
import com.erp.erp.user.entity.UserRole;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class UserService {
    private static final Map<String,String> SORTABLE = Map.of(
            "email","email",
            "fullName", "fullName",
            "createdAt","createdAt"
    );
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public UserResponse findById(Long id){
        return UserResponse.from(getOrThrow(id));
    }

public PageResponse<UserResponse> findAll(int page, int size, String sort){
        Pageable pageable = Paging.of(page,size,sort,SORTABLE,Sort.by("email"));
        return PageResponse.from(userRepository.findAll(pageable).map(UserResponse::from));
}

    private User getOrThrow(Long id){
        return userRepository.findById(id).orElseThrow(()->new NotFoundException("User not found"));
    }

    @Transactional
    public UserResponse create(CreateUserDto request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(request.fullName());
        user.getRoles().addAll(request.roles());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateRoles(Long id, UpdateRolesDto request, Long currentUserId){
        User user = getOrThrow(id);
      if(id.equals(currentUserId) && !request.roles().contains(UserRole.ADMIN)){
          throw new ConflictException("You cannot remove your own admin");
      }
        user.getRoles().clear();
        user.getRoles().addAll(request.roles());
        return UserResponse.from(user);
    }


}
