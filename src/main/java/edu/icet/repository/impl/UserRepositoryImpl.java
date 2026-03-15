package edu.icet.repository.impl;

import edu.icet.entity.UserEntity;
import edu.icet.repository.UserRepository;
import edu.icet.util.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private final JdbcTemplate template;

    @Override
    public UserEntity findByUsername(String username) {
        return template.queryForObject("SELECT * FROM users WHERE username = ?",(rs,rowNum)->
                new UserEntity(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password"),
                        Role.valueOf(rs.getString("role")),
                        rs.getBoolean("enabled")
        ),username);
    }

    @Override
    public UserEntity findByEmail(String email) {
        return template.queryForObject("SELECT * FROM users WHERE email=?",(rs, rowNum) -> new UserEntity(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("enabled")
        ) ,email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        return false;
    }

    @Override
    public UserEntity save(UserEntity userEntity) {
        return null;
    }
}
