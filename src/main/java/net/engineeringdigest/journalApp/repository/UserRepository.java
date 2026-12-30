package net.engineeringdigest.journalApp.repository;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.enums.AuthProviderType;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, ObjectId> {

  User findByUsername(String username);

  User deleteByUsername(String username);


  User findByProviderIdAndProviderType(String providerId, AuthProviderType providerType);

  User findByEmail(String email);

}

