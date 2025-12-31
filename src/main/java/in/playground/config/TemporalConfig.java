package in.playground.config;

import in.playground.activities.TravelActivitiesImpl;
import in.playground.workflow.TravelWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * now as per this flow {@link docs/application-flow-diagram.png} where we have queue named as 'TRAVEL_TASK_QUEUE', then we
 * also need WorkerFactory - which contains group of WORKER(s), then we also need gRPC stuffs to communicate to the TEMPORAL
 * Server from the application (i.e. from the Workflow Client)
 */
@Configuration
public class TemporalConfig {
    @Value("${temporal.address}")
    private String temporalAddress;


    /**
     * Creates and configures a WorkerFactory for Temporal workflows.
     * Registers the TravelWorkflow and its activities to the specified Task Queue.
     *
     * @param workflowServiceStubs - Temporal service stubs for communication with
     * @return
     */
    @Bean
    public WorkerFactory workerFactory(WorkflowServiceStubs workflowServiceStubs) {
        WorkflowClient workflowClient = WorkflowClient.newInstance(workflowServiceStubs);
        WorkerFactory workerFactory = WorkerFactory.newInstance(workflowClient);

        Worker worker = workerFactory.newWorker("TRAVEL_TASK_QUEUE");
        worker.registerWorkflowImplementationTypes(TravelWorkflowImpl.class); // since in the above task queue, workerFactory needs to pull the Workflow created.
        //worker.registerWorkflowImplementationTypes(null); // since in the above task queue, workerFactory needs to pull the Workflow created. Since as of now we have not created any workflow thus assign as @null.
        worker.registerActivitiesImplementations(new TravelActivitiesImpl()); // similarly, workerFactory also needs to pull into the task queue the Activities that is created.
        //worker.registerActivitiesImplementations(null); // similarly, workerFactory also needs to pull into the task queue the Activities that is created. Since as of now we have not created any ACTIVITES thus assign as @null.

        return workerFactory;
    }

    /**
     * Provides a WorkflowServiceStubs bean for connecting to the Temporal service.
     *
     *
     * NOTE: this stub is nothing but a Client to communicate to the Temporal server.
     * @return WorkflowServiceStubs instance.
     */
    @Bean
    public WorkflowServiceStubs workflowServiceStubs() {
        return WorkflowServiceStubs.newInstance(
                WorkflowServiceStubsOptions.newBuilder()
                        .setTarget(temporalAddress)
                        .build()
        );
    }

    /**
     * Starts the Temporal worker after the Spring context is initialized.
     *
     * Here we have initialized the Stub (which is WorkflowServiceStubs Bean) to the WorkerFactory.
     */
//    @PostConstruct
//    public void startWorker() {
//        workerFactory(workflowServiceStubs()).start();
//    }

    /**
     * Separate bean to start the WorkerFactory.
     * This allows Spring to inject the already-created workerFactory bean.
     */
    @Bean
    public WorkerStarter workerStarter(WorkerFactory workerFactory) {
        return new WorkerStarter(workerFactory);
    }

    static class WorkerStarter {
        WorkerStarter(WorkerFactory workerFactory) {
            workerFactory.start(); // safe, no manual bean creation
        }
    }
}
