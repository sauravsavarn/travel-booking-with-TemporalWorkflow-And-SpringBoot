package in.playground.activities;

import in.playground.dto.TravelRequest;
import io.temporal.activity.ActivityInterface;

/**
 * just declare all the Action you want to perform as part of this Activity.
 *
 * NOTE: here we can add individual object for Flight, Hotel and Transport. Just for simplicity i have used same DTO
 *       which contains states as userId, destination, travelDate & travelTime.
 *
 *       Take a note for all cancel Flight or Hotel or Transport method - in this approach what will happen for instance if
 *       in case bookTransport fails then, to compensate that the SAGA or the Temporal internally call cancelHotel and
 *       cancelFlight. User do not require to explicitly call it. It just required to give that to SAGA.Compensate in
 *       Temporal.
 */
@ActivityInterface
public interface TravelActivities {
    void bookFlight(TravelRequest travelRequest);
    void cancelFlight(TravelRequest travelRequest); // this cancelFlight method is created to rollback the transaction in case of any failure in any of the action whether the failure in booking transport action or failure in booking hotel action or failure in booking flight action. Thus, to handle cancel and rollback in either of the case.

    void bookHotel(TravelRequest travelRequest);
    void cancelHotel(TravelRequest travelRequest); // this cancelHotel method is created to rollback the transaction in case of any failure in any of the action whether the failure in booking transport action or failure in booking hotel action or failure in booking flight action. Thus, to handle cancel and rollback in either of the case.

    void bookTransport(TravelRequest travelRequest); // this Activity is same as Book the Cab.
    void cancelTransport(TravelRequest travelRequest); // this cancelTransport method is created to rollback the transaction in case of any failure in any of the action whether the failure in booking transport action or failure in booking hotel action or failure in booking flight action. Thus, to handle cancel and rollback in either of the case.

    void cancelBooking(TravelRequest travelRequest); // this Activity will handle Action related to cancel the booking. NOTE: this is added into Workflow to simulate the long-running operation and how Temporal comes to the rescue and advantage.
    void confirmBooking(TravelRequest travelRequest); // this Activity will handle Action related to confirm the booking. NOTE: this is added into Workflow to simulate the long-running operation and how Temporal comes to the rescue and advantage.
}
