package com.example.features.registration.infrastructure.persistence.jpa;

import com.example.features.registration.domain.model.*;
import com.example.features.registration.domain.ports.UserRepository;
import com.example.features.registration.infrastructure.persistence.jpa.entities.UserJpaEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implementación JPA del repositorio de usuarios.
 * Usa Spring Data JPA y transacciones.
 */
@Repository
@Transactional
public class JpaUserRepository implements UserRepository {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    @Override
    public void save(User user) {
        UserJpaEntity entity = toEntity(user);
        entityManager.merge(entity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(UserId id) {
        UserJpaEntity entity = entityManager.find(UserJpaEntity.class, id.value());
        return Optional.ofNullable(entity).map(this::toDomain);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(Username username) {
        try {
            UserJpaEntity entity = entityManager
                .createQuery("SELECT u FROM UserJpaEntity u WHERE u.username = :username", UserJpaEntity.class)
                .setParameter("username", username.value())
                .getSingleResult();
            return Optional.of(toDomain(entity));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(Email email) {
        try {
            UserJpaEntity entity = entityManager
                .createQuery("SELECT u FROM UserJpaEntity u WHERE u.email = :email", UserJpaEntity.class)
                .setParameter("email", email.value())
                .getSingleResult();
            return Optional.of(toDomain(entity));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(Username username) {
        Long count = entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u WHERE u.username = :username", Long.class)
            .setParameter("username", username.value())
            .getSingleResult();
        return count > 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(Email email) {
        Long count = entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u WHERE u.email = :email", Long.class)
            .setParameter("email", email.value())
            .getSingleResult();
        return count > 0;
    }
    
    @Override
    public void delete(UserId id) {
        UserJpaEntity entity = entityManager.find(UserJpaEntity.class, id.value());
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public long count() {
        return entityManager
            .createQuery("SELECT COUNT(u) FROM UserJpaEntity u", Long.class)
            .getSingleResult();
    }
    
    private UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(
            user.getId().value(),
            user.getUsername().value(),
            user.getEmail().value(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
    
    private User toDomain(UserJpaEntity entity) {
        return User.reconstitute(
            new UserId(entity.getId()),
            Username.of(entity.getUsername()),
            Email.of(entity.getEmail()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}