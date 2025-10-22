package com.kordyk.arrangementservice.domain.schedule.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.meet.entity.Meet;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
@Entity
public class Schedule {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @OneToMany(cascade = CascadeType.ALL,
          mappedBy = "schedule", fetch = FetchType.LAZY)
  @Exclude
  private Set<Meet> meets;

  @Column(nullable = false)
  private String timezoneIdentifier;

  @OneToMany(cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
  @Exclude
  @JsonIgnore
  private List<ClassLesson> lessons;

  @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE},
          fetch = FetchType.LAZY, optional = false)
  @Exclude
  @JsonIgnore
  private Group group;

    public void addMeet(final Meet meet) {
        if (meets == null) {
            meets = new HashSet<>();
        }
        this.meets.add(meet);
        if (meet != null) {
            meet.setSchedule(this);
        }
    }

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
        ? hibernateProxy.getHibernateLazyInitializer()
        .getPersistentClass() : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) {
      return false;
    }
    Schedule schedule = (Schedule) o;
    return getId() != null && Objects.equals(getId(), schedule.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy hibernateProxy
        ? hibernateProxy.getHibernateLazyInitializer()
        .getPersistentClass().hashCode() : getClass().hashCode();
  }
}
