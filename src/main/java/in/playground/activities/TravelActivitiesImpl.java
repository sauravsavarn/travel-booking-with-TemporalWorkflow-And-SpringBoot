package in.playground.activities;

import in.playground.dto.TravelRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Since this is the test and 1st application - here we might not be having independent services for bookFlight, bookHotel & bookTransport.
 * thus here we will be using the mock-service to showcase the use-case.
 * <p>
 * Thus, here we can implement different mechanism whatever fit to the Project needs.
 * <p>
 * NOTE: for the demo if we do not have these external service(s) available we can use the logger to mock the usability.
 *
 *
 * Also, note that this TravelActivitiesImpl needs to be called from the Workflow as per the Temporal architecture.
 *
 * Also, note that to compensate and Rollback the changes done to any-action (flight or hotel or cab), suppose now there is a
 * failure in transportBooking then to Rollback the changes, we will add Saga.Options in TravelWorkflowImpl class - which will
 * automatically call the cancelHotel and then cancelFlight as compensation.
 */
@Service
@Slf4j
public class TravelActivitiesImpl implements TravelActivities {

    @Override
    public void bookFlight(TravelRequest travelRequest) {
        // rest call to Flight Microservice.

        //
        log.info("Flight booked for user: {} to destination: {} on date: {}", travelRequest.getUserId(), travelRequest.getDestination(), travelRequest.getTravelDate());
    }

    @Override
    public void cancelFlight(TravelRequest travelRequest) {
        //
        log.info("🛑 Cancelling flight for user {} because of failure", travelRequest.getUserId());

        // logic to cancel flight booking will go here.
    }

    @Override
    public void bookHotel(TravelRequest travelRequest) {
        // similarly in bookHotel if it supports gRPC mechanism - you can simply do the gRPC call to Hotel Service.

        //
        log.info("Hotel booked for user: {} to destination: {} on date: {}", travelRequest.getUserId(), travelRequest.getDestination(), travelRequest.getTravelDate());
    }

    @Override
    public void cancelHotel(TravelRequest travelRequest) {
        //
        log.info("🛑 Cancelling hotel for user {} because of failure", travelRequest.getUserId());

        // logic to cancel hotel booking will go here.
    }

    @Override
    public void bookTransport(TravelRequest travelRequest) {
        // similarly if you want to use KAFKA, you can simply write the actual logic to send KAFKA Message to the Transport Service.

        //
        log.info("Transport booked for user: {} to destination: {} on date: {}", travelRequest.getUserId(), travelRequest.getDestination(), travelRequest.getTravelDate());

        // now simulate a failure to demonstrate compensation.
        throw new RuntimeException("Simulated transport arrangement failure!");
        // NOTE: since this is demonstrated so for happy path and check further features - we have commented out the exception throw behaviour from bookTransport method.
    }

    @Override
    public void cancelTransport(TravelRequest travelRequest) {
        //
        log.info("🛑 Cancelling transport for user {} because of failure", travelRequest.getUserId());

        // logic to cancel transport booking will go here.
    }

    @Override
    public void cancelBooking(TravelRequest travelRequest) {
        log.info("Cancelling booking for user: {} to destination: {} on date: {}", travelRequest.getUserId(), travelRequest.getDestination(), travelRequest.getTravelDate());

        /// /NOTE: Here in this method - we have to implement the logic to cancel the booking.
    }

    @Override
    public void confirmBooking(TravelRequest travelRequest) {
        log.info("Booking confirmed for user: {} to destination: {} on date: {}", travelRequest.getUserId(), travelRequest.getDestination(), travelRequest.getTravelDate());
    }
}
