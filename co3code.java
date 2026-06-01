import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LogisticsRoutingEngine {

    // Custom exception to detect negative cycles
    public static class NegativeCycleException extends RuntimeException {
        public NegativeCycleException(String message) {
            super(message);
        }
    }

    // Edge class
    public static class Edge {
        int source;
        int destination;
        double weight;

        public Edge(int source, int destination, double weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    // Bellman-Ford Algorithm
    public static double[] computeLowestTransitCosts(
            int verticesCount,
            List<Edge> edges,
            int sourceHub) {

        double[] costs = new double[verticesCount];

        Arrays.fill(costs, Double.POSITIVE_INFINITY);
        costs[sourceHub] = 0.0;

        // Relax all edges V-1 times
        for (int i = 1; i < verticesCount; i++) {
            for (Edge edge : edges) {
                if (costs[edge.source] != Double.POSITIVE_INFINITY
                        && costs[edge.source] + edge.weight < costs[edge.destination]) {

                    costs[edge.destination] =
                            costs[edge.source] + edge.weight;
                }
            }
        }

        // Check for negative cycle
        for (Edge edge : edges) {
            if (costs[edge.source] != Double.POSITIVE_INFINITY
                    && costs[edge.source] + edge.weight < costs[edge.destination]) {

                throw new NegativeCycleException(
                        "CRITICAL ERROR: Infinite negative loop detected between hub "
                                + edge.source + " and hub "
                                + edge.destination);
            }
        }

        return costs;
    }

    public static void main(String[] args) {

        int hubsCount = 5;

        List<Edge> routes = new ArrayList<>();

        routes.add(new Edge(0, 1, 6.0));
        routes.add(new Edge(0, 2, 7.0));
        routes.add(new Edge(1, 2, 8.0));
        routes.add(new Edge(1, 3, 5.0));

        // Negative-weight edges
        routes.add(new Edge(1, 4, -4.0));
        routes.add(new Edge(2, 3, -3.0));
        routes.add(new Edge(3, 1, -2.0));
        routes.add(new Edge(4, 3, 7.0));

        try {

            System.out.println(
                    "Executing Bellman-Ford Logistics Routing Optimizer...");

            double[] minimumCosts =
                    computeLowestTransitCosts(hubsCount, routes, 0);

            System.out.println(
                    "\n=== OPTIMAL ROUTING TARIFFS FROM PORT 0 ===");

            for (int i = 0; i < minimumCosts.length; i++) {
                System.out.printf(
                        "Hub ID: %d | Minimum Transit Cost: %.2f Million%n",
                        i,
                        minimumCosts[i]);
            }

        } catch (NegativeCycleException e) {

            System.err.println(
                    "\n[SYSTEM ALERT] Routing Aborted: "
                            + e.getMessage());
        }
    }
}
