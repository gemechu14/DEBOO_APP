package com.dxvalley.crowdfunding.userManager.user;

import com.dxvalley.crowdfunding.campaign.campaign.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {
    Optional<Users> findByUsername(String username);

    @Query(value = "SELECT * " +
            "FROM users WHERE document @@ to_tsquery(:searchPattern)" +
            "ORDER BY ts_rank(document,plainto_tsquery(:searchPattern)) DESC;", nativeQuery = true)
    List<Users> searchForUsers(String searchPattern);
}
