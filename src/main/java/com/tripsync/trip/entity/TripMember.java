package com.tripsync.trip.entity;

import com.tripsync.common.entity.BaseEntity;
import com.tripsync.trip.enums.TripMemberRole;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "trip_members", uniqueConstraints = @UniqueConstraint(
        name = "uk_trip_members_trip_user",
        columnNames = {"trip_id", "user_id"} // prevent the duplicate record
))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One Trip → Many TripMembers (Users)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    // One User → Many TripMembers (Trips)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "trip_member_role", length = 20, nullable = false)
    private TripMemberRole tripMemberRole = TripMemberRole.VIEWER;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;
}