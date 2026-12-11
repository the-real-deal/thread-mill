package threadmill.simulation;

import threadmill.simulation.controller.ThreadController;

/**
 * 
 * N-Body simulation - multithreaded version, without GUI
 * 
 * @author aricci
 */
public class SimulationCLIMain {

	public static void main(String[] args) {

		int nBodies = 5000;
		int nSteps = 100;

		ThreadController control = new ThreadController(nBodies, nSteps);

		log("Starting simulation with " + nBodies + " bodies - " + nSteps + " steps...");
		long startTime = System.nanoTime();

		control.init();
		try {
			control.join();
		} catch (InterruptedException ex) {
			System.getLogger(SimulationCLIMain.class.getName()).log(
					System.Logger.Level.ERROR,
					"Error while simulating bodies",
					ex);
		}

		double seconds = (System.nanoTime() - startTime) / 1e9;
		log(String.format("Simulation completed in %.3f seconds.", seconds));
	}

	private static void log(String msg) {
		System.out.println("[" + System.currentTimeMillis() + "] " + msg);
	}

}