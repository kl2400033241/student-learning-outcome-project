package com.fsad.outcometrack.repository;

import com.fsad.outcometrack.entity.User;
import com.fsad.outcometrack.entity.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(Role role);

    /** {@code pattern} is a lower-case LIKE pattern, e.g. "%ana%" (use "%" for all). */
    @Query("""
            select u from User u
            where u.role in :roles
              and (lower(u.fullName) like :pattern or lower(u.email) like :pattern)
            """)
    Page<User> search(@Param("roles") List<Role> roles, @Param("pattern") String pattern, Pageable pageable);

    @Query("""
            select u from User u
            where u.role = com.fsad.outcometrack.entity.enums.Role.STUDENT and u.active = true
              and (lower(u.fullName) like :pattern or lower(u.email) like :pattern)
            order by u.fullName
            """)
    List<User> searchActiveStudents(@Param("pattern") String pattern, Pageable pageable);
}
