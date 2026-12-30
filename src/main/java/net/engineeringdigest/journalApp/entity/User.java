package net.engineeringdigest.journalApp.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import net.engineeringdigest.journalApp.enums.AuthProviderType;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
  @Id
 private  ObjectId id;
  @Indexed(unique = true)
  @NonNull
 private String username;
 private String email;
 private String sentimentAnalysis;
 private String providerId;
 private AuthProviderType providerType;
 @NonNull
 private String password;

 @DBRef
 private List<JournalEntry> journalEntries=new ArrayList<>();

 private List<String> roles;


}
