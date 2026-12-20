package com.tripsync.itinerary.repository;

import com.tripsync.itinerary.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByItinerary_IdOrderByDisplayOrderAsc(Long itineraryId);

    List<Activity> findByItinerary_Trip_IdOrderByDisplayOrder(Long itineraryTripId);

}
