package com.tripsync.invitation.entity;

import com.tripsync.common.entity.BaseEntity;
import com.tripsync.invitation.enums.InvitationStatus;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.enums.TripMemberRole;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "trip_invitations",
        indexes = {
                @Index(
                        name = "idx_trip_invitations_email_status",
                        columnList = "invitee_email, invitation_status"
                )
        }
)
@Builder
public class TripInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // many invitations belong to one Trip.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    //  many invitations can be sent by one User.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by_id", nullable = false)
    private User invitedBy;

    @Column(name = "invitee_email", nullable = false, length = 150)
    private String inviteeEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposed_role", nullable = false, length = 20)
    private TripMemberRole proposedRole = TripMemberRole.VIEWER;

    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status", nullable = false, length = 20)
    private InvitationStatus invitationStatus = InvitationStatus.PENDING;

    @Column(name = "expired_at", nullable = false)
    private LocalDateTime expiredAt;
}