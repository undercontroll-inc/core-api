package com.undercontroll.infrastructure.persistence.repository;

import com.undercontroll.infrastructure.auth.AccountSessionState;
import com.undercontroll.infrastructure.persistence.entity.UserJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Integer> {

    @Query("""
            select new com.undercontroll.infrastructure.auth.AccountSessionState(u.userType, u.inFirstLogin, u.sessionVersion)
            from UserJpaEntity u where u.id = :id
            """)
    Optional<AccountSessionState> findSessionState(Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserJpaEntity u where u.id = :id")
    Optional<UserJpaEntity> findByIdForUpdate(Integer id);

    Optional<UserJpaEntity> findUserByEmail(String email);
    Optional<UserJpaEntity> findUserByPhone(String phone);
    Optional<UserJpaEntity> findUserByCpf(String cpf);

    @Query("SELECT u FROM UserJpaEntity u")
    List<UserJpaEntity> findSlice(Pageable pageable);

    @Query("SELECT u FROM UserJpaEntity u WHERE u.userType = 'CUSTOMER'")
    List<UserJpaEntity> findCustomers(Pageable pageable);

    @Query("SELECT u FROM UserJpaEntity u WHERE u.userType = 'CUSTOMER' AND u.id = :id")
    Optional<UserJpaEntity> findCustomerById(@Param("id") Integer id);

    @Query("SELECT u FROM UserJpaEntity u WHERE u.userType = 'CUSTOMER' AND u.email IS NOT NULL")
    List<UserJpaEntity> findCustomersWithEmail(Pageable pageable);

}
