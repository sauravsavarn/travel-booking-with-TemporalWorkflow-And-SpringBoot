package in.playground.workflow;

import in.playground.dto.TravelRequest;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 *  NOTE: from the Workflow we have to call the ACTIVITIES we have defined.
 */
@WorkflowInterface
public interface TravelWorkflow {
    @WorkflowMethod
    void bookTrip(TravelRequest travelRequest);

    @SignalMethod
    void sendConfirmationSignal();
}
