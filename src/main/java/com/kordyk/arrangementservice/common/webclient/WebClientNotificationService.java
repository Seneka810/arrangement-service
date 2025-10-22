package com.kordyk.arrangementservice.common.webclient;

import com.kordyk.arrangementservice.domain.member.dto.UserProfileResponseDto;
import com.kordyk.arrangementservice.domain.member.dto.notification.NotificationChannelDto;
import com.kordyk.arrangementservice.domain.member.dto.notification.NotificationConfigDto;
import com.kordyk.arrangementservice.domain.member.dto.notification.NotificationSettingsDto;
import com.kordyk.arrangementservice.domain.member.dto.notification.TopicSettingsDto;
import reactor.core.publisher.Mono;

import java.util.List;

public interface WebClientNotificationService {
    Mono<Void> sendNotification(UserProfileResponseDto userProfile);

    default NotificationConfigDto createNotificationConfig(
            final UserProfileResponseDto userProfile) {
        NotificationChannelDto notificationEmailChannel =
                new NotificationChannelDto(
                        NotificationChannelDto.ChannelName.EMAIL,
                        userProfile.email(),
                        true);
        NotificationChannelDto notificationTelegramChannel =
                new NotificationChannelDto(
                        NotificationChannelDto.ChannelName.TELEGRAM,
                        userProfile.email(),
                        true);
        NotificationSettingsDto
                notificationSettings =
                createNotificationSettings(notificationEmailChannel,
                        notificationTelegramChannel);
        return new NotificationConfigDto(userProfile.firstName(),
                null,
                userProfile.lastName(),
                notificationSettings);
    }

    default NotificationSettingsDto createNotificationSettings(
            final NotificationChannelDto notificationEmailChannel,
            final NotificationChannelDto notificationTelegramChannel) {
        TopicSettingsDto topicSignificantSettings =
                new TopicSettingsDto(TopicSettingsDto.Topic.SIGNIFICANT, true);
        TopicSettingsDto topicMarketingCampaignSettings =
                new TopicSettingsDto(TopicSettingsDto.Topic.MARKETING_CAMPAIGN,
                        true);
        return new NotificationSettingsDto(
                List.of(notificationEmailChannel,
                        notificationTelegramChannel),
                List.of(topicSignificantSettings,
                        topicMarketingCampaignSettings));
    }
}
