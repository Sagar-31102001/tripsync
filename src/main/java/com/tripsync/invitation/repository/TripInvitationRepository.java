package com.tripsync.invitation.repository;

import com.tripsync.invitation.entity.TripInvitation;
import com.tripsync.invitation.enums.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripInvitationRepository extends JpaRepository<TripInvitation, Long> {

    List<TripInvitation> findByInviteeEmailIgnoreCase(String inviteeEmail);

    List<TripInvitation> findByTrip_Id(Long id);

    Optional<TripInvitation> findByIdAndInviteeEmailIgnoreCase(Long id, String inviteeEmail);

    boolean existsByTrip_IdAndInviteeEmailIgnoreCaseAndInvitationStatus(Long id, String inviteeEmail,
                                                                        InvitationStatus status);
}
