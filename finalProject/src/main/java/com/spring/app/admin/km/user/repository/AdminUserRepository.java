package com.spring.app.admin.km.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spring.app.entity.km.User;

public interface AdminUserRepository extends JpaRepository<User, Long> {

}
