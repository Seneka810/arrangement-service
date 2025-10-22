package com.kordyk.arrangementservice.common.filter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Filter {
  private String groupName;
  private LocalDateTime startDateFrom;
  private LocalDateTime startDateTo;
  private List<UUID> memberIds;
  private String mentor;
}
