package com.kordyk.arrangementservice.domain.group.service;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.common.GroupSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupPageableSpecificationsTest {

    @InjectMocks
    private GroupSpecifications groupSpecifications;

    @Mock
    private AppPropertiesConfig appPropertiesConfig;

    @Mock
    private AppPropertiesConfig.PageSizeConfig pageSizeConfig;

    @Mock
    private AppPropertiesConfig.GroupLabelConfig groupLabelConfig;

    @BeforeEach
    void setUp() {
        when(appPropertiesConfig.pageSize()).thenReturn(pageSizeConfig);
    }

    @Test
    void validatePageable_ShouldSetDefaultPageSize_WhenPageSizeIsInvalid() {
        when(appPropertiesConfig.groupLabel()).thenReturn(groupLabelConfig);
        when(groupLabelConfig.startDate()).thenReturn("startDate");
        when(pageSizeConfig.ten()).thenReturn(10);

        Pageable input = PageRequest.of(0, 15);
        Pageable result = groupSpecifications.validatePageable(input);

        assertEquals(appPropertiesConfig.pageSize().ten(), result.getPageSize());
        assertEquals(0, result.getPageNumber());
        assertEquals(Sort.by(appPropertiesConfig.groupLabel().startDate()), result.getSort());
    }

    @Test
    void validatePageable_ShouldKeepPageSize_WhenPageSizeIsValid() {
        when(appPropertiesConfig.groupLabel()).thenReturn(groupLabelConfig);
        when(groupLabelConfig.startDate()).thenReturn("startDate");
        when(pageSizeConfig.twentyFive()).thenReturn(25);

        Pageable input = PageRequest.of(1, appPropertiesConfig.pageSize().twentyFive());
        Pageable result = groupSpecifications.validatePageable(input);

        assertEquals(appPropertiesConfig.pageSize().twentyFive(), result.getPageSize());
        assertEquals(1, result.getPageNumber());
        assertEquals(Sort.by(appPropertiesConfig.groupLabel().startDate()).ascending(),
                result.getSort());
    }

    @Test
    void validatePageable_ShouldApplyDefaultSort_WhenUnsorted() {
        when(appPropertiesConfig.groupLabel()).thenReturn(groupLabelConfig);
        when(groupLabelConfig.startDate()).thenReturn("startDate");
        when(pageSizeConfig.ten()).thenReturn(10);

        Pageable input = PageRequest.of(0, appPropertiesConfig.pageSize().ten());
        Pageable result = groupSpecifications.validatePageable(input);

        assertEquals(appPropertiesConfig.pageSize().ten(), result.getPageSize());
        assertEquals(0, result.getPageNumber());
        assertEquals(Sort.by(appPropertiesConfig.groupLabel().startDate()), result.getSort());
    }

    @Test
    void validatePageable_ShouldKeepProvidedSort_WhenSorted() {
        when(pageSizeConfig.fifty()).thenReturn(50);

        Sort customSort = Sort.by("groupName").ascending();
        Pageable input = PageRequest.of(2, appPropertiesConfig.pageSize().fifty(), customSort);
        Pageable result = groupSpecifications.validatePageable(input);

        assertEquals(appPropertiesConfig.pageSize().fifty(), result.getPageSize());
        assertEquals(2, result.getPageNumber());
        assertEquals(customSort, result.getSort());
    }
}