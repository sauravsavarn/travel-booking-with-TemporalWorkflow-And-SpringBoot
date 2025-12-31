package in.playground.starter;

import in.playground.dto.TravelRequest;
import in.playground.workflow.TravelWorkflow;
import io.temporal.api.workflowservice.v1.WorkflowServiceGrpc;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Since from our WorkflowClient we have to call Temporal server (as per application-flow-diagram.png) and we can call
 * this using the gRPC Stub.
 *
 * Thus, in this call we need to first inject the Workflow Service Stub given by the Temporal Server.
 *
 * Since this Starter class is created - so finally the last step is to create the REST Endpoint to call this Starter class.
 */
@Component
public class TravelBookingWorkflowStarter {

    @Autowired
    private WorkflowServiceStubs serviceStubs;

    /**
     * write a method to start the Workflow.
     *
     */
    public void startWorkFlow(TravelRequest travelRequest) {
        // here we created the Object of WorkflowClient.
        WorkflowClient workflowClient = WorkflowClient.newInstance(serviceStubs);

        // this one is our workflow and we are telling this particular workflow all the activity Task will be pushed to
        // the task queue 'TRAVEL_TASK_QUEUE'. This is what our matching service does which push all the Task(s) into
        // the queue. That is why we have defined queue details here. Also here we have set the unique ID for each
        // workflow
        TravelWorkflow workflow = workflowClient.newWorkflowStub(
                TravelWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue("TRAVEL_TASK_QUEUE")
                        .setWorkflowId("travel_"+travelRequest.getUserId())
                        .build()
        );

        // we have called here the bookTrip() method to start the Workflow. Once this is called - all the ACTIVITIES
        // inside the TravelActivities impl. class will be called.
        WorkflowClient.start(workflow::bookTrip, travelRequest);

    }

    /**
     * Now finally we can send the confirmation signal to the Workflow i.e. call this method using the REST Controller -
     * in order to update the Flag to 'TRUE'.
     *
     * @param userId
     */
    public void sendConfirmationSignal(String userId) {
        // again we have to create the Object of WorkflowClient.
        WorkflowClient workflowClient = WorkflowClient.newInstance(serviceStubs);

        String workflowId = "travel_" + userId;
        TravelWorkflow workflow = workflowClient.newWorkflowStub(TravelWorkflow.class, workflowId);
        workflow.sendConfirmationSignal();
    }
}
