package threadmill.simulation.model.executorframework;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import threadmill.simulation.exceptions.InfiniteForceException;
import threadmill.simulation.model.Body;
import threadmill.simulation.model.Simulation;
import threadmill.simulation.model.geometry.P2d;
import threadmill.simulation.model.geometry.V2d;

/**
 * ExecutorFrameworkSimulation
 */
public class ExecutorFrameworkSimulation implements Simulation {
    private final ExecutorService exec;
    private List<Body> bodies;
    final List<Callable<Void>> tasks = new ArrayList<>();

    public ExecutorFrameworkSimulation() {
        this.exec = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() + 1);
    }

    @Override
    public void init(List<Body> bodies) {
        this.bodies = bodies;
    }

    @Override
    public void initRandom(int nBodies) {
        Random rand = new Random(System.currentTimeMillis());
        bodies = new ArrayList<>();
        for (int i = 0; i < nBodies; i++) {
            double x = -1.0 + 2.0 * rand.nextDouble();
            double y = -1.0 + 2.0 * rand.nextDouble();
            double vx = -0.1 + 0.2 * rand.nextDouble();
            double vy = -0.1 + 0.2 * rand.nextDouble();
            double m = 1 + rand.nextDouble() * 9;
            Body b = new Body(i, new P2d(x, y), new V2d(vx, vy), 0.01, m);
            bodies.add(b);
        }
    }

    @Override
    public void computeStep(double dt) {
        /* update bodies velocity */
        try {
            for (int i = 0; i < bodies.size(); i++) {
                Body b = bodies.get(i);

                /* compute total force on bodies */
                tasks.add(() -> {
                    V2d totalForce = new V2d(0, 0);
                    for (int j = 0; j < bodies.size(); j++) {
                        Body otherBody = bodies.get(j);
                        if (!b.equals(otherBody)) {
                            try {
                                V2d forceByOtherBody = b.computeGForceBy(otherBody);
                                totalForce.sum(forceByOtherBody);
                            } catch (InfiniteForceException ex) {
                            }
                        }
                    }
                    b.updateVelocity(new V2d(totalForce).scalarMul(1.0 / b.getMass()), dt);
                    return null;
                });
            }
            exec.invokeAll(this.tasks);
            tasks.clear();
            /* compute bodies new pos */
            for (Body b : this.bodies) {
                b.updatePos(dt);
            }
        } catch (InterruptedException ex) {
            System.getLogger(ExecutorFrameworkSimulation.class.getName()).log(System.Logger.Level.ERROR, (String) null,
                    ex);
        }
    }

    @Override
    public List<Body> getBodies() {
        return this.bodies;
    }

    @Override
    public void shutdown() {
        exec.shutdown();
    }

}