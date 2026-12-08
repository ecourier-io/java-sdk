package io.ecourier.sdk;

import java.time.Instant;
import java.util.Optional;

/** Common delivery metadata for webhook notifications. */
public abstract class WebhookEvent {
  private final String eventId;
  private final WebhookEventType event;
  private final Optional<Instant> occurredAt;
  private final Optional<Integer> version;
  private final Optional<String> teamId;
  private final Optional<Mode> mode;
  private final Optional<String> companyId;

  WebhookEvent(Fields fields, WebhookEventType event) {
    eventId =
        fields
            .optional("event_id", Fields::string)
            .orElseThrow(() -> new IllegalArgumentException("Missing event_id"));
    this.event = event;
    occurredAt = fields.optional("occurred_at", Fields::instant);
    version = fields.optional("version", Fields::integer);
    teamId = fields.optional("team_id", Fields::string);
    mode = fields.optional("mode", value -> Mode.of(Fields.string(value)));
    companyId = fields.optional("company_id", Fields::string);
  }

  /** {@return the unique identifier used to deduplicate deliveries} */
  public String getEventId() {
    return eventId;
  }

  /** {@return the kind of event} */
  public WebhookEventType getEvent() {
    return event;
  }

  /** {@return the instant the event was recorded} */
  public Optional<Instant> getOccurredAt() {
    return occurredAt;
  }

  /** {@return the event schema version} */
  public Optional<Integer> getVersion() {
    return version;
  }

  /** {@return the team that owns the event} */
  public Optional<String> getTeamId() {
    return teamId;
  }

  /** {@return whether the event occurred in test or live mode} */
  public Optional<Mode> getMode() {
    return mode;
  }

  /** {@return the associated company, when available} */
  public Optional<String> getCompanyId() {
    return companyId;
  }
}
