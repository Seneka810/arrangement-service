package com.kordyk.arrangementservice.domain.classlesson.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kordyk.arrangementservice.domain.assesment.entity.Assessment;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.reference.entity.Reference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.ToString.Exclude;
import org.hibernate.proxy.HibernateProxy;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Entity(name = "class")
public class ClassLesson {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false)
  private String summary;

  @Column(nullable = false)
  private String description;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String homework;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @Exclude
  @JsonIgnore
  private List<Reference> references;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @Exclude
  @JsonIgnore
  private List<Assessment> assessments;

  @ManyToMany(mappedBy = "lessons")
  @Exclude
  @JsonIgnore
  private Set<Group> groups = new HashSet<>();

  @Override
  public final boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || this.getClass() != o.getClass()) {
      return false;
    }
    Class<?> oEffectiveClass = o instanceof HibernateProxy hibernateProxy
        ? hibernateProxy.getHibernateLazyInitializer().getPersistentClass()
        : o.getClass();
    Class<?> thisEffectiveClass = this instanceof HibernateProxy hibernateProxy
        ? hibernateProxy.getHibernateLazyInitializer().getPersistentClass()
        : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) {
      return false;
    }
    ClassLesson that = (ClassLesson) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy hibernateProxy
        ? hibernateProxy.getHibernateLazyInitializer()
            .getPersistentClass()
            .hashCode()
        : getClass().hashCode();
  }
}
