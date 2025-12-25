package com.argo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.argo.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

	 User findByUserName(String userName);
	void deleteByUserName(String userName);

}
