package in.playground.controller;

import in.playground.dto.TravelRequest;
import in.playground.starter.TravelBookingWorkflowStarter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/travel")
public class TravelWorkflowController {

    @Autowired
    private TravelBookingWorkflowStarter starter;

    /**
     * define an Endpoint to start the Travel Booking Workflow.
     *
     * @param travelRequest
     * @return
     */
    @PostMapping("/book")
    public ResponseEntity<String> bookTravel(@RequestBody TravelRequest travelRequest) {
        starter.startWorkFlow(travelRequest);
        return ResponseEntity.ok("Travel booking workflow started for user:  " + travelRequest.getUserId());
    }

    // Endpoint to confirm the booking by sending a signal to the Workflow.
    @PostMapping("/confirm/{userId}")
    public ResponseEntity<String> confirmBooking(@RequestParam String userId) {
        starter.sendConfirmationSignal(userId);
        return ResponseEntity.ok("✅ Booking confirmed by user:  " + userId);
    }
}
