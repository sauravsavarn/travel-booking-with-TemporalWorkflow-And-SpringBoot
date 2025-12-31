package in.playground.workflow;

import in.playground.activities.TravelActivities;
import in.playground.activities.TravelActivitiesImpl;
import in.playground.dto.TravelRequest;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Saga;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.Workflow;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * From this WorkFlow implementation class - we need to call the Activities methods.
 *
 * Thus, from the below code we can see that the Workflow starts from line 24, then we are getting the Activities Object
 * then each activity will be called - and the request then will go to each activity implementation - where in real-time
 * from within the Activity implementation class 'likewise here TravelActivitiesImpl.java', call to each and every service(s)
 * will take place from within that class.
 *
 * Finally, to bring this Workflow in effect register this to the WORKER defined inside the TemporalConfig class.
 */
@Service
@Slf4j
public class TravelWorkflowImpl implements TravelWorkflow {

    private boolean isUserConfirmed = false;

    /// to signal isUserConfirmed to 'TRUE' when the workflow is running - note initially we have defined this as FALSE - when and how this value can be changed to TRUE.
    /// this can happen using below annotation '@SignalMethod' - this annotation helps to signal to the WORKFLOW or to the Temporal Server  saying that -
    /// 'OK User is interested to Confirm it or User has confirmed - something like this'.
    @SignalMethod
    public void sendConfirmationSignal() {
        log.info("📩 Received user confirmation signal");
        isUserConfirmed = true;
    } ///NOTE: this confirmation signal method we have to define and call from the Starter class.


    @Override
    public void bookTrip(TravelRequest travelRequest) {
        log.info("starting travel booking for user: {}", travelRequest.getUserId());

        ///  we are then calling the 1st activity which is BookFlight.
        TravelActivities activities = Workflow.newActivityStub(TravelActivities.class,
                ActivityOptions.newBuilder()
                        .setStartToCloseTimeout(Duration.ofSeconds(10))
                        .setRetryOptions(
                                RetryOptions.newBuilder()
                                        .setMaximumAttempts(3)
                                        .build()
                        ) /// /NOTE: this Retry option for Activity denotes that in case of any exception to the ACTIVITY - Temporal itself will retry for 3 times. NOTE: if this RetryOption is not configured then automatically Temporal will retry for MAX 10 times automatically and this is the default settings. Just to override that behaviour we have explicitly configured to retry for 3 times in case of any exception.
                        .build());

        // defining the Saga for compensating the failure to call and cancel all the ACTION(s) i.e. Rollback the changes as part
        // of the compensation in case there is any exception occurred in any of the activity - bookFlight or bookHotel or bookTransport.
        // In order to support this compensation - cancel methods for these actions are declared and then defined into interface
        // 'TravelActivities' and respective class 'TravelActivitiesImpl'.
        Saga.Options sagaOptions = new Saga.Options.Builder()
                .setParallelCompensation(false)
                        .build();
        Saga saga = new Saga(sagaOptions); // finally creating Object of Saga and provided options as created above.

        try {
            ///  above will give the Activity Object which here is 'travelActivities'.

            /// /now since we have the Activity Object - we are going to call each and every method.
            /// /NOTE: currently here we are going with the synchronous call, but you can make it Concurrent or you can make
            /// /      it run asynchronously.
            activities.bookFlight(travelRequest);
            saga.addCompensation(() -> activities.cancelFlight(travelRequest)); // add this compensation to saga such that it will call this action - in case of any exception or failure.
            activities.bookHotel(travelRequest);
            saga.addCompensation(() -> activities.cancelHotel(travelRequest)); // add this compensation to saga such that it will call this action - in case of any exception or failure.
            activities.bookTransport(travelRequest);
            saga.addCompensation(() -> activities.cancelTransport(travelRequest)); // add this compensation to saga such that it will call this action - in case of any exception or failure.

                /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// ///
                /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// ///
                /// /till now, we have seen about AUTO RETRIES & TIMEOUT HANDLING. Let us check now (i.e. simulate) for Long-running       ///
                /// /workflows use-case and how Temporal helps in Long-running workflows.                                                  ///
                /// /NOTE: these long-running Task can wait for hours/days/months/years as per the desired business requirement & use-case ///
                /// /      and these all will be handled by the Temporal unless until it (i.e. Temporal) gets the signal.                  ///
                /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// ///
                /// ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////// ///
                /// /For instance here in the bookTrip workflow - we are just doing the bookFlight, bookHotel & bookTransport. Those are the
                /// /3 different ACTIVITIES we are invoking. Now what we want is to wait for 24 hours or 1 day, within this period if the
                /// /user is not giving the confirmation about their booking, then simply we have to go-ahead and cancel the booking.
                /// /This is the simple validation we want to apply.
                /// /NOTE: on the long-running TASK if you want to apply the validation saying that wait for sometime then within that
                /// /      period, if there will be no-response from the User then you want to rollback the entire flow. How we can do
                /// /      that and that is where Temporal helps in.
                /// / Here using Temporal the approach to do this is straight-forward using below code -
                log.info("waiting for USER confirmation for 2 minutes ...");
                boolean isConfirmed = Workflow.await(Duration.ofMinutes(2),
                        () -> isUserConfirmed); ///which means for Temporal to wait for the given Duration. for demo purpose we have given 2 minutes else in real scenarios this can be 24 hours or anything like that.
                /// /NOTE: the 2nd parameter to await is the flag to confirm if USER has given his/her confirmation or otherwise.
                /// /THUS as per above logic of wait - it the USER is not confirmation within 2 minutes, then otherwise we have to Rollback the entire transaction.
                /// /Now we have to validate this, if user not confirmed then cancel the booking or otherwise if user confirms then finally confirm the booking.
                if(!isConfirmed) {
                    log.info("User did not confirmed within 2 minutes, cancelling the booking for the user: {}", travelRequest.getUserId());
                    /// /then cancel the booking. For that we have to create 1 activity - 1) to cancel the booking.
                    activities.cancelBooking(travelRequest);
                    return;
                } else {
                    log.info("User confirmed the booking : {}", travelRequest.getUserId());
                    /// /then confirm the booking. For that we have to create 1 activity - 1) to confirm the booking.
                    activities.confirmBooking(travelRequest);
                }

                ///
                //log.info("Travel booking completed for user: {}", travelRequest.getUserId());
        } catch (Exception e) {
            log.info("❌ Error during travel booking for the user: {}. Initiating compensation. ", travelRequest.getUserId());
            saga.compensate(); // and then in case of exception finally ask Saga to compensate.
        }

        ///
        log.info("Travel booking completed for user: {}", travelRequest.getUserId());

    }
}
